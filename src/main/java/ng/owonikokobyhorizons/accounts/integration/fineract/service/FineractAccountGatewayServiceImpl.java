package ng.owonikokobyhorizons.accounts.integration.fineract.service;

import lombok.extern.slf4j.Slf4j;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.request.CreateFineractAccountRequest;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.response.CreateFineractAccountResponse;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.response.CreateFineractClientResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import javax.net.ssl.*;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.LocalDate;

@Service
@Slf4j
public class FineractAccountGatewayServiceImpl implements FineractAccountGatewayService {
    private static final int PERSON_LEGAL_FORM_ID = 1;

    private final long savingsProductId;
    private final RestClient restClient;

    public FineractAccountGatewayServiceImpl(
            @Value("${fineract.base.url}") String fineractBaseUrl,
            @Value("${fineract.insecure.ssl}") boolean insecureSsl,
            @Value("${fineract.tenant.id}") String tenantId,
            @Value("${fineract.username}") String username,
            @Value("${fineract.password}") String password,
            @Value("${fineract.savings.product-id}") long savingsProductId) {
        this.savingsProductId = savingsProductId;
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(fineractBaseUrl)
                .defaultHeader("Fineract-Platform-TenantId", tenantId)
                .defaultHeaders(headers -> headers.setBasicAuth(https://github.com/femi0911/owonikoko.gitsername, password));
        if (insecureSsl) configureFineractSSLBy(builder);
        this.restClient = builder.build();
    }

    private static void configureFineractSSLBy(RestClient.Builder builder) {
        try {
            TrustManager[] trustAllManagers = retrieveTrustAllManagers();
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllManagers, new SecureRandom());
            SimpleClientHttpRequestFactory requestFactory = getSimpleClientHttpRequestFactory(sslContext);
            builder.requestFactory(requestFactory);
        } catch (GeneralSecurityException exception) {
            throw new RuntimeException(exception);
        }
    }

    private static TrustManager[] retrieveTrustAllManagers() {
        return new TrustManager[]{
            new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {

                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {

                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }

            }
        };
    }

    private static SimpleClientHttpRequestFactory getSimpleClientHttpRequestFactory (SSLContext sslContext){
            HostnameVerifier trustAllHostnames = (hostname, session) -> true;

            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory() {
                @Override
                protected void prepareConnection(HttpURLConnection connection, String httpMethod)
                        throws IOException {
                    super.prepareConnection(connection, httpMethod);
                    if (connection instanceof HttpsURLConnection httpsConnection) {
                        httpsConnection.setSSLSocketFactory(sslContext.getSocketFactory());
                        httpsConnection.setHostnameVerifier(trustAllHostnames);
                    }
                }
            };
            return requestFactory;
        }


    @Override
    public CreateFineractAccountResponse createAccount(CreateFineractAccountRequest request) {
        String today = LocalDate.now().toString();
        String dateFormat = "yyyy-MM-dd";
        var clientRequest = new CreateClientRequest(request.firstName(), request.lastName(), PERSON_LEGAL_FORM_ID, 1L, true, today,
                today, request.externalId(), request.mobileNo(), "en", dateFormat);
        var clientEntity = restClient.post()
                .uri("/api/v1/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .body(clientRequest)
                .retrieve()
                .toEntity(CreateFineractClientResponse.class);
        log.debug("Fineract client creation returned {}", clientEntity.getStatusCode());
        var client = clientEntity.getBody();
        if (!clientEntity.getStatusCode().is2xxSuccessful() || client == null || client.getClientId() == null) {
            throw new IllegalStateException("Fineract returned no client ID. HTTP status: " + clientEntity.getStatusCode());
        }

        var savingsRequest = new CreateSavingsRequest(client.getClientId(), savingsProductId, request.accountNumber(),
                today, "en", dateFormat);
        var savingsEntity = restClient.post()
                .uri("/api/v1/savingsaccounts")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(savingsRequest)
                .retrieve()
                .toEntity(JsonNode.class);
        log.debug("Fineract savings application returned {}", savingsEntity.getStatusCode());
        var savings = savingsEntity.getBody();
        Long savingsId = savings == null ? null : readSavingsId(savings);
        if (!savingsEntity.getStatusCode().is2xxSuccessful()) {
            log.error("ERROR::: {}", savingsEntity);
            throw new IllegalStateException("Fineract returned no savings account ID. HTTP status: "
                    + savingsEntity.getStatusCode()
                    + ", content type: " + savingsEntity.getHeaders().getContentType()
                    + ", response shape: " + (savings == null ? "empty" : savings.getNodeType())
                    + ", JSON fields: " + (savings == null ? "[]" : savings.propertyNames()));
        }

        var result = new CreateFineractAccountResponse();
        result.setClientId(client.getClientId());
        result.setSavingsId(savingsId);
        return result;
    }

    private record CreateClientRequest(String firstname, String lastname, int legalFormId,
                                       long officeId, boolean active, String activationDate,
                                       String submittedOnDate, String externalId, String mobileNo,
                                       String locale, String dateFormat) {
    }

    private record CreateSavingsRequest(long clientId, long productId, String accountNo, String submittedOnDate,
                                        String locale, String dateFormat) {
    }

    private static Long readSavingsId(JsonNode savings) {
        JsonNode id = savings.path("savingsId");
        if (id.isMissingNode() || id.isNull()) {
            id = savings.path("resourceId");
        }
        return id.isIntegralNumber() && id.canConvertToLong() ? id.longValue() : null;
    }
}

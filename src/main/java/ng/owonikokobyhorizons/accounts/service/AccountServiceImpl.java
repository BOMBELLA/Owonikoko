package ng.owonikokobyhorizons.accounts.service;

import lombok.extern.slf4j.Slf4j;
import ng.owonikokobyhorizons.accounts.dto.CreateAccountRequest;
import ng.owonikokobyhorizons.accounts.dto.response.CreateAccountResponse;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.request.CreateFineractAccountRequest;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.response.CreateFineractAccountResponse;
import ng.owonikokobyhorizons.accounts.integration.fineract.service.FineractAccountGatewayService;
import ng.owonikokobyhorizons.accounts.model.Account;
import ng.owonikokobyhorizons.accounts.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService{
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private FineractAccountGatewayService fineractAccountGatewayService;
    @Value("${fineract.tenant.id}")
    private String fineractTenantId;

    @Override
    public CreateAccountResponse createAccount(CreateAccountRequest createAccountRequest) {
        String firstName = createAccountRequest.getFirstName();
        String lastName = createAccountRequest.getLastName();
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("First name and last name are required");
        }
        Account account = new Account();
        account.setPhoneNumber(createAccountRequest.getPhoneNumber());
        account.setPassword(createAccountRequest.getPassword());
        account.setAccountName(firstName.strip() + " " + lastName.strip());
        account = accountRepository.save(account);
        var request = new CreateFineractAccountRequest(firstName.strip(), lastName.strip(),
                account.getId().toString(), account.getPhoneNumber(), account.getPhoneNumber());
        CreateFineractAccountResponse fineractAccountResponse = fineractAccountGatewayService.createAccount(request);
        log.info("Created account::: {}, {}", fineractAccountResponse, fineractTenantId);
        account.setAccountNumber(request.accountNumber());
        account.setFineractClientId(fineractAccountResponse.getClientId());
        account.setFineractSavingsId(fineractAccountResponse.getSavingsId());
        accountRepository.save(account);
        return new CreateAccountResponse(account.getAccountNumber(), "Account created successfully");
    }
}

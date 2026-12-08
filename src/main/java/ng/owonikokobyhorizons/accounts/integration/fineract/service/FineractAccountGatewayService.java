package ng.owonikokobyhorizons.accounts.integration.fineract.service;

import ng.owonikokobyhorizons.accounts.integration.fineract.dto.request.CreateFineractAccountRequest;
import ng.owonikokobyhorizons.accounts.integration.fineract.dto.response.CreateFineractAccountResponse;

public interface FineractAccountGatewayService {
    CreateFineractAccountResponse createAccount(CreateFineractAccountRequest createFineractAccountRequest);
}

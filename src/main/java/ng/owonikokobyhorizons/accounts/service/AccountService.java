package ng.owonikokobyhorizons.accounts.service;

import ng.owonikokobyhorizons.accounts.dto.CreateAccountRequest;
import ng.owonikokobyhorizons.accounts.dto.response.CreateAccountResponse;

public interface AccountService {
    CreateAccountResponse createAccount(CreateAccountRequest createAccountRequest);
}

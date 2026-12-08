package ng.owonikokobyhorizons.accounts.service;

import ng.owonikokobyhorizons.accounts.dto.CreateAccountRequest;
import ng.owonikokobyhorizons.accounts.dto.response.CreateAccountResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Test
    void canCreateAccountSuccessfully(){
        //1. build account creation request
        CreateAccountRequest createAccountRequest =  new CreateAccountRequest();
        createAccountRequest.setFirstName("Test");
        createAccountRequest.setLastName("Customer");
        createAccountRequest.setPhoneNumber("07038456418");
        createAccountRequest.setPassword("password");
        //2. call create account
        CreateAccountResponse response = accountService.createAccount(createAccountRequest);
        //3. assert
        assertThat(response).isNotNull();
        assertThat(response.accountNumber()).isEqualTo(createAccountRequest.getPhoneNumber());
        assertThat(response.message()).isEqualTo("Account created successfully");
    }
}

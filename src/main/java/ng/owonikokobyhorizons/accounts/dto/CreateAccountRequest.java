package ng.owonikokobyhorizons.accounts.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CreateAccountRequest {
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String password;
}

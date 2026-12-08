package ng.owonikokobyhorizons.accounts.integration.fineract.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
public class CreateFineractAccountResponse {
    private Long clientId;
    private Long savingsId;
}

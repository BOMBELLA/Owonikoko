package ng.owonikokobyhorizons.accounts.integration.fineract.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateFineractClientResponse {
    /**
     *
     {
     "officeId": 1,
     "clientId": 1,
     "resourceId": 1,
     "savingsId": 10
     }
     */
    private Long officeId;
    private Long clientId;
    private Long resourceId;
    private Long savingsId;

}

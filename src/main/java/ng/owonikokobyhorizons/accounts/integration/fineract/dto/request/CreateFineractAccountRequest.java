package ng.owonikokobyhorizons.accounts.integration.fineract.dto.request;

public record CreateFineractAccountRequest(String firstName, String lastName, String externalId, String accountNumber, String mobileNo) {
}

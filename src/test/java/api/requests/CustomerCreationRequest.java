package api.requests;

public class CustomerCreationRequest {

    private String orgId;
    private String cardProgramId;
    private String fullName;
    private String gender;
    private String dateOfBirth;
    private String email;
    private String mobile;

    // FIXED: Added 'String' before each parameter
    public CustomerCreationRequest(String orgId, String cardProgramId, String fullName, String gender, String dateOfBirth, String email, String mobile) {
        this.orgId = orgId;
        this.cardProgramId = cardProgramId;
        this.fullName = fullName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.mobile = mobile;
    }

    public String getOrgId() { return orgId; }
    public String getCardProgramId() { return cardProgramId; }
    public String getFullName() { return fullName; }
    public String getGender() { return gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getEmail() { return email; }
    public String getMobile() { return mobile; }
}
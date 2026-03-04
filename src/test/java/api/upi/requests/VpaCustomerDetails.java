package api.upi.requests;

/**
 * Customer details for VPA create request body.
 */
public class VpaCustomerDetails {
    private String customerName;
    private String ifsc;
    private String accountType;
    private String accountRefNumber;
    private String maskedAccountNumber;

    public VpaCustomerDetails() {
    }

    public VpaCustomerDetails(String customerName, String ifsc, String accountType,
                              String accountRefNumber, String maskedAccountNumber) {
        this.customerName = customerName;
        this.ifsc = ifsc;
        this.accountType = accountType;
        this.accountRefNumber = accountRefNumber;
        this.maskedAccountNumber = maskedAccountNumber;
    }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getAccountRefNumber() { return accountRefNumber; }
    public void setAccountRefNumber(String accountRefNumber) { this.accountRefNumber = accountRefNumber; }
    public String getMaskedAccountNumber() { return maskedAccountNumber; }
    public void setMaskedAccountNumber(String maskedAccountNumber) { this.maskedAccountNumber = maskedAccountNumber; }
}

package api.requests;

public class CustomerKYC {
    private String mobile;
    private String kycType;
    private String status;
    private String expiry;
    private String mode;
    private String issuerCode;

    // Constructor
    public CustomerKYC(String mobile, String kycType, String status, String expiry, String mode, String issuerCode) {
        this.mobile = mobile;
        this.kycType = kycType;
        this.status = status;
        this.expiry = expiry;
        this.mode = mode;
        this.issuerCode = issuerCode;
    }

    // Getters
    public String getMobile() {
        return mobile;
    }

    public String getKycType() {
        return kycType;
    }

    public String getStatus() {
        return status;
    }

    public String getExpiry() {
        return expiry;
    }

    public String getMode() {
        return mode;
    }

    public String getIssuerCode() {
        return issuerCode;
    }
}

package api.requests;

import java.util.List;

public class OrganizationRequest {
    private Org org;
    private Admin admin;
    private List<Issuer> issuers;
    private List<Address> addresses;
    private List<Document> documents;

    // ---> FIXED: walletBased belongs at the ROOT level <---
    private Boolean walletBased;

    // Standard Constructor updated
    public OrganizationRequest(Org org, Admin admin, List<Issuer> issuers, List<Address> addresses, List<Document> documents, Boolean walletBased) {
        this.org = org;
        this.admin = admin;
        this.issuers = issuers;
        this.addresses = addresses;
        this.documents = documents;
        this.walletBased = walletBased;
    }

    // Getters
    public Org getOrg() { return org; }
    public Admin getAdmin() { return admin; }
    public List<Issuer> getIssuers() { return issuers; }
    public List<Address> getAddresses() { return addresses; }
    public List<Document> getDocuments() { return documents; }
    public Boolean getWalletBased() { return walletBased; }

    // ==========================================
    // Nested Classes for the payload structure
    // ==========================================

    public static class Org {
        public String name, description, businessType, displayName, relationManagerId;
        public Org(String name, String description, String businessType, String displayName, String relationManagerId) {
            this.name = name;
            this.description = description;
            this.businessType = businessType;
            this.displayName = displayName;
            this.relationManagerId = relationManagerId;
        }
    }

    public static class Admin {
        public String name, mobile, email;
        public Admin(String name, String mobile, String email) {
            this.name = name;
            this.mobile = mobile;
            this.email = email;
        }
    }

    public static class Issuer {
        public String issuerCode, issuerAccountNumber, issuerAccountIFSC, clientId, physicalGiftCardBusinessName, virtualGiftCardBusinessName, issuerAccountType;

        // ---> FIXED: Removed walletBased from here <---
        public Issuer(String issuerCode, String issuerAccountNumber, String issuerAccountIFSC, String clientId, String physicalGiftCardBusinessName, String virtualGiftCardBusinessName, String issuerAccountType) {
            this.issuerCode = issuerCode;
            this.issuerAccountNumber = issuerAccountNumber;
            this.issuerAccountIFSC = issuerAccountIFSC;
            this.clientId = clientId;
            this.physicalGiftCardBusinessName = physicalGiftCardBusinessName;
            this.virtualGiftCardBusinessName = virtualGiftCardBusinessName;
            this.issuerAccountType = issuerAccountType;
        }
    }

    public static class Address {
        public String addressType, address1, address2, city, countryISOCode, pinCode, state, landmark;
        public Address(String addressType, String address1, String address2, String city, String countryISOCode, String pinCode, String state, String landmark) {
            this.addressType = addressType;
            this.address1 = address1;
            this.address2 = address2;
            this.city = city;
            this.countryISOCode = countryISOCode;
            this.pinCode = pinCode;
            this.state = state;
            this.landmark = landmark;
        }
    }

    public static class Document {
        public String id, docType, docValue, docImage, countryISOCode, issuerCode, orgId, filename;
        public Document(String id, String docType, String docValue, String docImage, String countryISOCode, String issuerCode, String orgId, String filename) {
            this.id = id;
            this.docType = docType;
            this.docValue = docValue;
            this.docImage = docImage;
            this.countryISOCode = countryISOCode;
            this.issuerCode = issuerCode;
            this.orgId = orgId;
            this.filename = filename;
        }
    }
}
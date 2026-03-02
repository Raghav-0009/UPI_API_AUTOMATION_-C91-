package api.requests;

import java.util.List;

public class ProgramCreationRequest {
    private String orgId;
    private String name;
    private String issuerProgramId;
    private String fileType;
    private String approvedImageId;
    private boolean isDigitalOnly;
    private boolean enableNCMCWallet;
    private boolean fourthEmbossLineAllowed;
    private boolean pinMailer;
    private RulesJson rulesJson;
    private String cardImageUrl;
    private boolean staticProduct;
    private int maxCardsPerCustomer;

    // Standard Constructor
    public ProgramCreationRequest(String orgId, String name, String issuerProgramId, String fileType,
                              String approvedImageId, boolean isDigitalOnly, boolean enableNCMCWallet,
                              boolean fourthEmbossLineAllowed, boolean pinMailer, RulesJson rulesJson,
                              String cardImageUrl, boolean staticProduct, int maxCardsPerCustomer) {
        this.orgId = orgId;
        this.name = name;
        this.issuerProgramId = issuerProgramId;
        this.fileType = fileType;
        this.approvedImageId = approvedImageId;
        this.isDigitalOnly = isDigitalOnly;
        this.enableNCMCWallet = enableNCMCWallet;
        this.fourthEmbossLineAllowed = fourthEmbossLineAllowed;
        this.pinMailer = pinMailer;
        this.rulesJson = rulesJson;
        this.cardImageUrl = cardImageUrl;
        this.staticProduct = staticProduct;
        this.maxCardsPerCustomer = maxCardsPerCustomer;
    }

    // Getters (Required for Jackson to convert this object to JSON)
    public String getOrgId() { return orgId; }
    public String getName() { return name; }
    public String getIssuerProgramId() { return issuerProgramId; }
    public String getFileType() { return fileType; }
    public String getApprovedImageId() { return approvedImageId; }
    public boolean isDigitalOnly() { return isDigitalOnly; } // Note: Jackson uses "is" for booleans instead of "get"
    public boolean isEnableNCMCWallet() { return enableNCMCWallet; }
    public boolean isFourthEmbossLineAllowed() { return fourthEmbossLineAllowed; }
    public boolean isPinMailer() { return pinMailer; }
    public RulesJson getRulesJson() { return rulesJson; }
    public String getCardImageUrl() { return cardImageUrl; }
    public boolean isStaticProduct() { return staticProduct; }
    public int getMaxCardsPerCustomer() { return maxCardsPerCustomer; }

    // Nested Class for the payload structure
    public static class RulesJson {
        public String version, zeroFilterMatchBehaviour;
        public List<Object> rules; // Using Object for an empty array

        public RulesJson(String version, String zeroFilterMatchBehaviour, List<Object> rules) {
            this.version = version;
            this.zeroFilterMatchBehaviour = zeroFilterMatchBehaviour;
            this.rules = rules;
        }
    }
}
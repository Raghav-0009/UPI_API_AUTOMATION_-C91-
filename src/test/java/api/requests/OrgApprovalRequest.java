package api.requests;

public class OrgApprovalRequest {
    private String entityId;
    private String entityType;
    private String issuerCode;

    public OrgApprovalRequest(String entityId, String entityType, String issuerCode) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.issuerCode = issuerCode;
    }

    // Getters are required for Jackson to convert this object to JSON
    public String getEntityId() { return entityId; }
    public String getEntityType() { return entityType; }
    public String getIssuerCode() { return issuerCode; }
}
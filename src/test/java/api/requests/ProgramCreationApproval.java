package api.requests;

public class ProgramCreationApproval {

    private String entityId;
    private String entityType;

    public ProgramCreationApproval(String entityId, String entityType) {
        this.entityId = entityId;
        this.entityType = entityType;
    }
    public String getEntityId(){
        return entityId;
    }
    public String getEntityType(){
        return entityType;
    }
}

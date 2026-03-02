package api.requests;

import java.util.Map;

public class CustomerAccountLoadRequest {
    private String accId;
    private String orgId;
    private String refId;
    private String source;
    private String narration;
    private Map<String, Double> appAmountMap;
    public CustomerAccountLoadRequest(){
    }
    public CustomerAccountLoadRequest(String accId, String orgId, String refId, String source, String narration, Map<String, Double> appAmountMap){
        this.accId=accId;
        this.orgId=orgId;
        this.refId=refId;
        this.source=source;
        this.narration=narration;
        this.appAmountMap=appAmountMap;
    }
    public String getAccId(){
        return accId;
        }
    public String getOrgId(){
        return orgId;
        }
    public String getRefId(){
        return refId;
        }
    public String getSource(){
        return source;
        }
    public String getNarration(){
        return narration;
        }
    public Map<String, Double> getAppAmountMap(){
        return appAmountMap;
    }
}

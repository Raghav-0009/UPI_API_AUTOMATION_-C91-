package api.requests;

public class OrgMoneyLoad {
    private String orgId;
    private String issuerCode;
    private String utrNumber;
    private String transferDate;
    private String txnMode;
    private String amount;

    public OrgMoneyLoad(String orgId,String issuerCode,String utrNumber,String transferDate,String txnMode, String amount) {
        this.orgId = orgId;
        this.issuerCode = issuerCode;
        this.utrNumber = utrNumber;
        this.transferDate = transferDate;
        this.txnMode = txnMode;
        this.amount = amount;
    }

    public String getOrgId() { return orgId; }
    public String getIssuerCode() { return issuerCode; }
    public String getUtrNumber() { return utrNumber; }
    public String getTransferDate() { return transferDate; }
    public String getTxnMode() { return txnMode; }
    public String getAmount() { return amount; }
}

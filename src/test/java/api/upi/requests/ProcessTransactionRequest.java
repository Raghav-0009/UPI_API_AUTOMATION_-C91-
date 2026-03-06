package api.upi.requests;

/**
 * Wrapper for POST /app/v1/txn/process: reqSrc, reqMsgId, body (payerDetails, payeeDetails, txn fields).
 */
public class ProcessTransactionRequest {
    private String reqSrc;
    private String reqMsgId;
    private Body body;

    public static class Body {
        private String testCaseId;
        private PayerDetails payerDetails;
        private PayeeDetails payeeDetails;
        private String upiPin;
        private String txnAmount;
        private String currency;
        private String txnType;
        private String initiationMode;
        private String purpose;
        private String originalTxnId;

        public Body() {
        }

        public Body(String testCaseId, PayerDetails payerDetails, PayeeDetails payeeDetails,
                   String upiPin, String txnAmount, String currency, String txnType,
                   String initiationMode, String purpose, String originalTxnId) {
            this.testCaseId = testCaseId;
            this.payerDetails = payerDetails;
            this.payeeDetails = payeeDetails;
            this.upiPin = upiPin;
            this.txnAmount = txnAmount;
            this.currency = currency;
            this.txnType = txnType;
            this.initiationMode = initiationMode;
            this.purpose = purpose;
            this.originalTxnId = originalTxnId;
        }

        public String getTestCaseId() { return testCaseId; }
        public void setTestCaseId(String testCaseId) { this.testCaseId = testCaseId; }
        public PayerDetails getPayerDetails() { return payerDetails; }
        public void setPayerDetails(PayerDetails payerDetails) { this.payerDetails = payerDetails; }
        public PayeeDetails getPayeeDetails() { return payeeDetails; }
        public void setPayeeDetails(PayeeDetails payeeDetails) { this.payeeDetails = payeeDetails; }
        public String getUpiPin() { return upiPin; }
        public void setUpiPin(String upiPin) { this.upiPin = upiPin; }
        public String getTxnAmount() { return txnAmount; }
        public void setTxnAmount(String txnAmount) { this.txnAmount = txnAmount; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public String getTxnType() { return txnType; }
        public void setTxnType(String txnType) { this.txnType = txnType; }
        public String getInitiationMode() { return initiationMode; }
        public void setInitiationMode(String initiationMode) { this.initiationMode = initiationMode; }
        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }
        public String getOriginalTxnId() { return originalTxnId; }
        public void setOriginalTxnId(String originalTxnId) { this.originalTxnId = originalTxnId; }
    }

    public static class PayerDetails {
        private String vpa;
        private String name;
        private String ifsc;
        private String accountType;
        private String accountRefNumber;
        private String mcc;
        private DeviceInfo deviceInfo;

        public PayerDetails() {
        }

        public PayerDetails(String vpa, String name, String ifsc, String accountType,
                            String accountRefNumber, String mcc, DeviceInfo deviceInfo) {
            this.vpa = vpa;
            this.name = name;
            this.ifsc = ifsc;
            this.accountType = accountType;
            this.accountRefNumber = accountRefNumber;
            this.mcc = mcc;
            this.deviceInfo = deviceInfo;
        }

        public String getVpa() { return vpa; }
        public void setVpa(String vpa) { this.vpa = vpa; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getIfsc() { return ifsc; }
        public void setIfsc(String ifsc) { this.ifsc = ifsc; }
        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }
        public String getAccountRefNumber() { return accountRefNumber; }
        public void setAccountRefNumber(String accountRefNumber) { this.accountRefNumber = accountRefNumber; }
        public String getMcc() { return mcc; }
        public void setMcc(String mcc) { this.mcc = mcc; }
        public DeviceInfo getDeviceInfo() { return deviceInfo; }
        public void setDeviceInfo(DeviceInfo deviceInfo) { this.deviceInfo = deviceInfo; }
    }

    public static class PayeeDetails {
        private String vpa;
        private String name;
        private String mcc;

        public PayeeDetails() {
        }

        public PayeeDetails(String vpa, String name, String mcc) {
            this.vpa = vpa;
            this.name = name;
            this.mcc = mcc;
        }

        public String getVpa() { return vpa; }
        public void setVpa(String vpa) { this.vpa = vpa; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getMcc() { return mcc; }
        public void setMcc(String mcc) { this.mcc = mcc; }
    }

    public ProcessTransactionRequest() {
    }

    public ProcessTransactionRequest(String reqSrc, String reqMsgId, Body body) {
        this.reqSrc = reqSrc;
        this.reqMsgId = reqMsgId;
        this.body = body;
    }

    public String getReqSrc() { return reqSrc; }
    public void setReqSrc(String reqSrc) { this.reqSrc = reqSrc; }
    public String getReqMsgId() { return reqMsgId; }
    public void setReqMsgId(String reqMsgId) { this.reqMsgId = reqMsgId; }
    public Body getBody() { return body; }
    public void setBody(Body body) { this.body = body; }
}

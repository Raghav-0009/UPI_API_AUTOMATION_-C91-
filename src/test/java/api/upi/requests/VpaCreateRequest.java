package api.upi.requests;

/**
 * Wrapper for POST /app/v1/vpa/create: reqSrc, reqMsgId, body(deviceInfo + customerDetails).
 */
public class VpaCreateRequest {
    private String reqSrc;
    private String reqMsgId;
    private Body body;

    public static class Body {
        private DeviceInfo deviceInfo;
        private VpaCustomerDetails customerDetails;

        public Body() {
        }

        public Body(DeviceInfo deviceInfo, VpaCustomerDetails customerDetails) {
            this.deviceInfo = deviceInfo;
            this.customerDetails = customerDetails;
        }

        public DeviceInfo getDeviceInfo() { return deviceInfo; }
        public void setDeviceInfo(DeviceInfo deviceInfo) { this.deviceInfo = deviceInfo; }
        public VpaCustomerDetails getCustomerDetails() { return customerDetails; }
        public void setCustomerDetails(VpaCustomerDetails customerDetails) { this.customerDetails = customerDetails; }
    }

    public VpaCreateRequest() {
    }

    public VpaCreateRequest(String reqSrc, String reqMsgId, Body body) {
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

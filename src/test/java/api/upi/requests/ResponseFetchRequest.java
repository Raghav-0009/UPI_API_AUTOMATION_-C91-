package api.upi.requests;

/**
 * POJO for POST /app/v1/response/fetch request body.
 * <p>
 * Structure: reqSrc, reqMsgId, body { action, messageId, deviceInfo }.
 * deviceInfo: mobile, geocode, location, ip, deviceType, deviceId, os, app, telecom.
 */
public class ResponseFetchRequest {
    private String reqSrc;
    private String reqMsgId;
    private Body body;

    public static class Body {
        private String action;
        private String messageId;
        private DeviceInfo deviceInfo;

        public Body() {
        }

        public Body(String action, String messageId, DeviceInfo deviceInfo) {
            this.action = action;
            this.messageId = messageId;
            this.deviceInfo = deviceInfo;
        }

        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        public String getMessageId() { return messageId; }
        public void setMessageId(String messageId) { this.messageId = messageId; }
        public DeviceInfo getDeviceInfo() { return deviceInfo; }
        public void setDeviceInfo(DeviceInfo deviceInfo) { this.deviceInfo = deviceInfo; }
    }

    public ResponseFetchRequest() {
    }

    public ResponseFetchRequest(String reqSrc, String reqMsgId, Body body) {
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

    /**
     * Builds a request matching the curl sample (POSTMAN, CREATE_VPA, sample deviceInfo).
     * Override reqMsgId/messageId and deviceInfo as needed.
     */
    public static ResponseFetchRequest sample() {
        DeviceInfo deviceInfo = new DeviceInfo(
                "919759305155",
                "72.9918372,19.1737834",
                "Sarjapur Road, Bangalore, KA, IN",
                "10.193.72.15",
                "MOB",
                "be9d94cb583147c9",
                "Android5.1",
                "io.tcc.test.app",
                "Airtel"
        );
        Body body = new Body("CREATE_VPA", "ebd1b927-68ad-4264-98b6-3ce50249489b", deviceInfo);
        return new ResponseFetchRequest("POSTMAN", "880dbc16-d3db-42b1-8971-71e2296fa698", body);
    }
}

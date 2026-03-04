package api.upi.requests;

/**
 * Wrapper for POST /app/v1/response/fetch: reqSrc, reqMsgId, body(action, messageId, deviceInfo).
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
}

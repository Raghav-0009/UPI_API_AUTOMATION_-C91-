package api.upi.requests;

/**
 * Device info used in app APIs (VPA create, response fetch).
 */
public class DeviceInfo {
    private String mobile;
    private String geocode;
    private String location;
    private String ip;
    private String deviceType;
    private String deviceId;
    private String os;
    private String app;
    private String telecom;

    public DeviceInfo() {
    }

    public DeviceInfo(String mobile, String geocode, String location, String ip,
                      String deviceType, String deviceId, String os, String app, String telecom) {
        this.mobile = mobile;
        this.geocode = geocode;
        this.location = location;
        this.ip = ip;
        this.deviceType = deviceType;
        this.deviceId = deviceId;
        this.os = os;
        this.app = app;
        this.telecom = telecom;
    }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getGeocode() { return geocode; }
    public void setGeocode(String geocode) { this.geocode = geocode; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }
    public String getApp() { return app; }
    public void setApp(String app) { this.app = app; }
    public String getTelecom() { return telecom; }
    public void setTelecom(String telecom) { this.telecom = telecom; }
}

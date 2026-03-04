package api.upi.test_classes;

import api.upi.endpoints.ResponseFetchApi;
import api.upi.requests.DeviceInfo;
import api.upi.requests.ResponseFetchRequest;
import config.ConfigManager;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

@Feature("Response Fetch API")
public class ResponseFetchApiTest {

    private ResponseFetchApi responseFetchApi;

    @BeforeMethod
    public void setup() {
        responseFetchApi = new ResponseFetchApi();
    }

    private void ensureSetup() {
        if (responseFetchApi == null) responseFetchApi = new ResponseFetchApi();
    }

    /**
     * Builds DeviceInfo from config (vpa.device.*) and customer mobile from config.
     */
    private DeviceInfo buildDeviceInfo(String customerMobile) {
        String deviceId = ConfigManager.getProperty("vpa.device.id");
        String app = ConfigManager.getProperty("vpa.device.app");
        if (deviceId == null) deviceId = "be9d94cb583147c9";
        if (app == null) app = "io.tcc.test.app";
        return new DeviceInfo(
                customerMobile,
                ConfigManager.getProperty("vpa.device.geocode"),
                ConfigManager.getProperty("vpa.device.location"),
                ConfigManager.getProperty("vpa.device.ip"),
                "MOB",
                deviceId,
                ConfigManager.getProperty("vpa.device.os"),
                app,
                ConfigManager.getProperty("vpa.device.telecom")
        );
    }

    @Test(groups = {"smoke", "regression", "response-fetch", "e2e"}, description = "Fetch response for action (CREATE_VPA)")
    @Description("Calls POST /app/v1/response/fetch with reqMsgId and body.messageId from VPA creation (vpa.create.reqMsgId). Run after VpaApiTest or set vpa.create.reqMsgId/response.fetch.messageId in config.")
    public void testFetchResponse() {
        ensureSetup();

        String customerMobile = ConfigManager.getProperty("existing.customer.mobile");
        if (customerMobile == null || customerMobile.isEmpty()) {
            customerMobile = ConfigManager.getProperty("vpa.customer.mobile");
        }
        if (customerMobile == null) customerMobile = "919158653756";

        String action = ConfigManager.getProperty("response.fetch.action");
        if (action == null || action.isEmpty()) action = "CREATE_VPA";

        // messageId and reqMsgId: use reqMsgId from VPA creation (stored by VpaApiTest), else config/fallback
        String vpaCreateReqMsgId = ConfigManager.getProperty("vpa.create.reqMsgId");
        if (vpaCreateReqMsgId == null || vpaCreateReqMsgId.isEmpty()) {
            vpaCreateReqMsgId = ConfigManager.getProperty("response.fetch.messageId");
        }
        if (vpaCreateReqMsgId == null || vpaCreateReqMsgId.isEmpty()) {
            vpaCreateReqMsgId = UUID.randomUUID().toString();
        }
        String messageId = vpaCreateReqMsgId;
        String reqMsgId = vpaCreateReqMsgId;
        DeviceInfo deviceInfo = buildDeviceInfo(customerMobile);
        ResponseFetchRequest.Body body = new ResponseFetchRequest.Body(action, messageId, deviceInfo);
        ResponseFetchRequest payload = new ResponseFetchRequest("POSTMAN", reqMsgId, body);

        Response response = responseFetchApi.fetchResponse(payload);

        Assert.assertEquals(response.getStatusCode(), 200, "Response fetch should return 200");

        // Optionally persist VPA from fetch result for downstream tests
        String fetchVpa = response.jsonPath().getString("content.data.vpa");
        if (fetchVpa == null || fetchVpa.isEmpty()) fetchVpa = response.jsonPath().getString("content.vpa");
        if (fetchVpa != null && !fetchVpa.isEmpty()) {
            ConfigManager.setProperty("existing.vpa", fetchVpa);
            ConfigManager.setProperty("existing.vpa.id", fetchVpa);
        }
    }
}

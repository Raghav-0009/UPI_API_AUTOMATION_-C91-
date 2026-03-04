package api.upi.test_classes;

import api.upi.endpoints.VpaApi;
import api.upi.requests.DeviceInfo;
import api.upi.requests.VpaCreateRequest;
import api.upi.requests.VpaCustomerDetails;
import config.ConfigManager;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

@Feature("VPA Create")
public class VpaApiTest {

    private VpaApi vpaApi;

    @BeforeMethod
    public void setup() {
        vpaApi = new VpaApi();
    }

    private void ensureSetup() {
        if (vpaApi == null) vpaApi = new VpaApi();
    }

    /**
     * Builds DeviceInfo from config (device_id, device_app, etc.) and customer mobile from context/config.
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

    @Test(groups = {"smoke", "regression", "single-vpa", "pair-customer-vpa", "e2e"}, description = "Create VPA")
    @Description("Creates VPA using customer/account data from context or config and asserts create response.")
    public void testCreateVpa(ITestContext context) {
        ensureSetup();

        // ---------- 1. Get values from context (set by customer/program flow) or config ----------
        String customerMobile = (String) context.getAttribute("customerMobile");
        if (customerMobile == null || customerMobile.isEmpty()) {
            customerMobile = ConfigManager.getProperty("existing.customer.mobile");
        }
        if (customerMobile == null || customerMobile.isEmpty()) {
            customerMobile = ConfigManager.getProperty("vpa.customer.mobile");
        }
        String customerName = (String) context.getAttribute("customerName");
        if (customerName == null || customerName.isEmpty()) {
            customerName = ConfigManager.getProperty("existing.customer.name");
        }
        if (customerName == null || customerName.isEmpty()) {
            customerName = ConfigManager.getProperty("vpa.customer.name");
        }
        String accountRefNumber = (String) context.getAttribute("sharedAccountId");
        if (accountRefNumber == null || accountRefNumber.isEmpty()) {
            accountRefNumber = ConfigManager.getProperty("existing.account.id");
        }
        String maskedAccountNumber = (String) context.getAttribute("maskedAccountNumber");
        if (maskedAccountNumber == null || maskedAccountNumber.isEmpty()) {
            maskedAccountNumber = ConfigManager.getProperty("existing.masked.account.number");
        }
        if (maskedAccountNumber == null || maskedAccountNumber.isEmpty()) {
            maskedAccountNumber = ConfigManager.getProperty("vpa.masked.account.number");
        }
        Assert.assertNotNull(maskedAccountNumber, "maskedAccountNumber is required. Set existing.masked.account.number or vpa.masked.account.number in config.properties (or run customer flow first).");
        Assert.assertNotNull(customerMobile, "customer_mobile is required. Set existing.customer.mobile or vpa.customer.mobile in config.properties (or run customer flow first).");
        Assert.assertNotNull(customerName, "acc_customerName is required. Set existing.customer.name or vpa.customer.name in config.properties (or run customer flow first).");
        Assert.assertNotNull(accountRefNumber, "acc_refNumber is required. Set existing.account.id in config.properties (or run customer flow first).");

        String accType = ConfigManager.getProperty("vpa.acc.type");
        if (accType == null) accType = "PPIWALLET";
        String ifsc = ConfigManager.getProperty("vpa.acc.ifsc");
        if (ifsc == null) ifsc = "MKNP0000001";

        // ---------- 2. Build VPA create request ----------
        DeviceInfo deviceInfo = buildDeviceInfo(customerMobile);
        VpaCustomerDetails customerDetails = new VpaCustomerDetails(
                customerName, ifsc, accType, accountRefNumber, maskedAccountNumber
        );
        String vpaCreateReqMsgId = UUID.randomUUID().toString();
        VpaCreateRequest.Body createBody = new VpaCreateRequest.Body(deviceInfo, customerDetails);
        VpaCreateRequest createPayload = new VpaCreateRequest(
                "POSTMAN",
                vpaCreateReqMsgId,
                createBody
        );

        // ---------- 3. Call create VPA ----------
        Response createResponse = vpaApi.createVpa(createPayload);

        Assert.assertEquals(createResponse.getStatusCode(), 200, "VPA create should return 200");

        // Store reqMsgId from VPA create response (or request) for response/fetch API
        String reqMsgIdForFetch = createResponse.jsonPath().getString("body.reqMsgId");
        if (reqMsgIdForFetch == null || reqMsgIdForFetch.isEmpty()) {
            reqMsgIdForFetch = createResponse.jsonPath().getString("reqMsgId");
        }
        if (reqMsgIdForFetch == null || reqMsgIdForFetch.isEmpty()) {
            reqMsgIdForFetch = vpaCreateReqMsgId;
        }
        ConfigManager.setProperty("vpa.create.reqMsgId", reqMsgIdForFetch);

        // Store VPA from create response for further APIs
        String vpa = createResponse.jsonPath().getString("content.vpa");
        if (vpa == null || vpa.isEmpty()) {
            vpa = createResponse.jsonPath().getString("vpa");
        }
        if (vpa != null && !vpa.isEmpty()) {
            ConfigManager.setProperty("existing.vpa", vpa);
        }

        // ---------- 4. Assert VPA create response: statusCode (00 = success, B427 = VPA already exists) ----------
        String statusCode = createResponse.jsonPath().getString("body.statusCode");
        if (statusCode == null) statusCode = createResponse.jsonPath().getString("statusCode");
        String statusMessage = createResponse.jsonPath().getString("body.statusMessage");
        if (statusMessage == null) statusMessage = createResponse.jsonPath().getString("statusMessage");
        boolean createSuccess = "00".equals(statusCode) || "B427".equals(statusCode);
        Assert.assertTrue(createSuccess, "VPA create statusCode should be 00 or B427, got: " + statusCode + " - " + statusMessage);
    }
}

package api.upi.test_classes;

import api.upi.endpoints.ProcessTransactionApi;
import api.upi.endpoints.ResponseFetchApi;
import api.upi.requests.DeviceInfo;
import api.upi.requests.ProcessTransactionRequest;
import api.upi.requests.ResponseFetchRequest;
import config.ConfigManager;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

@Feature("Process Transaction")
public class ProcessTransactionTest {

    private ProcessTransactionApi processTransactionApi;
    private ResponseFetchApi responseFetchApi;

    @BeforeMethod
    public void setup() {
        processTransactionApi = new ProcessTransactionApi();
        responseFetchApi = new ResponseFetchApi();
    }

    private void ensureSetup() {
        if (processTransactionApi == null) processTransactionApi = new ProcessTransactionApi();
        if (responseFetchApi == null) responseFetchApi = new ResponseFetchApi();
    }

    private DeviceInfo buildDeviceInfo(String mobile) {
        String deviceId = ConfigManager.getProperty("vpa.device.id");
        String app = ConfigManager.getProperty("vpa.device.app");
        if (deviceId == null) deviceId = "be9d94cb583147c9";
        if (app == null) app = "io.tcc.test.app";
        return new DeviceInfo(
                mobile,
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

    private static String getJsonPathValue(Response response, String primaryPath, String fallbackPath) {
        String value = response.jsonPath().getString(primaryPath);
        if (value == null || value.isEmpty()) {
            value = response.jsonPath().getString(fallbackPath);
        }
        return value;
    }

    @Test(groups = {"smoke", "regression", "process-txn", "e2e"}, description = "Process Transaction")
    @Description("Calls process transaction API with payer/payee details and asserts response.")
    public void testProcessTransaction(ITestContext context) {
        ensureSetup();

        // ---------- 1. Get values from context or config ----------
        String payerVpa = (String) context.getAttribute("payerVpa");
        if (payerVpa == null || payerVpa.isEmpty()) {
            payerVpa = ConfigManager.getProperty("existing.vpa");
        }
        if (payerVpa == null || payerVpa.isEmpty()) {
            payerVpa = ConfigManager.getProperty("txn.payer.vpa");
        }
        String payerName = (String) context.getAttribute("payerName");
        if (payerName == null || payerName.isEmpty()) {
            payerName = ConfigManager.getProperty("existing.customer.name");
        }
        if (payerName == null || payerName.isEmpty()) {
            payerName = ConfigManager.getProperty("txn.payer.name");
        }
        String accountRefNumber = (String) context.getAttribute("sharedAccountId");
        if (accountRefNumber == null || accountRefNumber.isEmpty()) {
            accountRefNumber = ConfigManager.getProperty("existing.account.id");
        }
        if (accountRefNumber == null || accountRefNumber.isEmpty()) {
            accountRefNumber = ConfigManager.getProperty("txn.payer.accountRefNumber");
        }
        String customerMobile = (String) context.getAttribute("customerMobile");
        if (customerMobile == null || customerMobile.isEmpty()) {
            customerMobile = ConfigManager.getProperty("existing.customer.mobile");
        }
        if (customerMobile == null || customerMobile.isEmpty()) {
            customerMobile = ConfigManager.getProperty("vpa.customer.mobile");
        }

        String testCaseId = ConfigManager.getProperty("txn.testCaseId");
        if (testCaseId == null) testCaseId = "PR_UDIR_3";
        String ifsc = ConfigManager.getProperty("vpa.acc.ifsc");
        if (ifsc == null) ifsc = "MKNP0000001";
        String accountType = ConfigManager.getProperty("vpa.acc.type");
        if (accountType == null) accountType = "PPIWALLET";
        String payeeVpa = ConfigManager.getProperty("txn.payee.vpa");
        if (payeeVpa == null) payeeVpa = "PR_UDIR_14";
        String payeeName = ConfigManager.getProperty("txn.payee.name");
        if (payeeName == null) payeeName = payerName != null ? payerName : "Sherlene Marquardt";
        String txnAmount = ConfigManager.getProperty("txn.amount");
        if (txnAmount == null) txnAmount = "80.00";

        Assert.assertNotNull(payerVpa, "Payer VPA is required. Set existing.vpa or txn.payer.vpa in config.");
        Assert.assertNotNull(payerName, "Payer name is required. Set existing.customer.name or txn.payer.name in config.");
        Assert.assertNotNull(accountRefNumber, "Account ref number is required. Set existing.account.id or txn.payer.accountRefNumber in config.");
        Assert.assertNotNull(customerMobile, "Customer mobile is required for deviceInfo.");

        // ---------- 2. Build process transaction request ----------
        DeviceInfo deviceInfo = buildDeviceInfo(customerMobile);
        ProcessTransactionRequest.PayerDetails payerDetails = new ProcessTransactionRequest.PayerDetails(
                payerVpa, payerName, ifsc, accountType, accountRefNumber, "0000", deviceInfo
        );
        ProcessTransactionRequest.PayeeDetails payeeDetails = new ProcessTransactionRequest.PayeeDetails(
                payeeVpa, payeeName, "0000"

        );
        ProcessTransactionRequest.Body body = new ProcessTransactionRequest.Body(
                testCaseId="PR_UDIR", payerDetails, payeeDetails,
                null, txnAmount, "INR", "PAY", "00", "00", null
        );
        String reqMsgId = UUID.randomUUID().toString();
        ProcessTransactionRequest payload = new ProcessTransactionRequest("POSTMAN", reqMsgId, body);

        // ---------- 3. Call process transaction ----------
        Response response = processTransactionApi.processTransaction(payload);

        Assert.assertEquals(response.getStatusCode(), 200, "Process transaction should return 200");

        String statusCode = getJsonPathValue(response, "body.statusCode", "statusCode");
        String statusMessage = getJsonPathValue(response, "body.statusMessage", "statusMessage");
        Assert.assertNotNull(statusCode, "Response should contain statusCode");
        // Pass if statusCode is 00 or statusMessage is "REQUEST IS BEING PROCESSED"
        boolean success = "00".equals(statusCode)
                || (statusMessage != null && statusMessage.trim().equalsIgnoreCase("REQUEST IS BEING PROCESSED"));
        Assert.assertTrue(success, "Process transaction should have statusCode 00 or statusMessage 'REQUEST IS BEING PROCESSED', got: " + statusCode + " - " + statusMessage);

        // ---------- 4. Hit ResponseFetchApi (required after any UPI API) ----------
        String action = ConfigManager.getProperty("txn.response.fetch.action");
        if (action == null || action.isEmpty()) action = "PROCESS_TXN";

        ResponseFetchRequest.Body fetchBody = new ResponseFetchRequest.Body(action, reqMsgId, deviceInfo);
        ResponseFetchRequest fetchPayload = new ResponseFetchRequest("POSTMAN", UUID.randomUUID().toString(), fetchBody);

        Response fetchResponse = responseFetchApi.fetchResponse(fetchPayload);

        Assert.assertEquals(fetchResponse.getStatusCode(), 200, "Response fetch should return 200");

        String fetchStatusCode = getJsonPathValue(fetchResponse, "body.statusCode", "statusCode");
        String fetchStatusMessage = getJsonPathValue(fetchResponse, "body.statusMessage", "statusMessage");
        Assert.assertNotNull(fetchStatusCode, "Response fetch should contain statusCode");
        boolean fetchSuccess = "G005".equals(fetchStatusCode);
        Assert.assertTrue(fetchSuccess, "Response fetch statusCode should be 00, got: " + fetchStatusCode + " - " + fetchStatusMessage);
    }
}

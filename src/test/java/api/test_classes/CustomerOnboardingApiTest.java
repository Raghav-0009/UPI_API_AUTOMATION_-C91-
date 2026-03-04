package api.test_classes;

import api.endpoints.CreateCustomerApi;
import api.requests.CustomerAccountLoadRequest;
import api.requests.CustomerCreationRequest;
import api.requests.CustomerKYC;
import com.github.javafaker.Faker;
import config.ConfigManager;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import config.ConfigFlushListener;

@Listeners(ConfigFlushListener.class)
@Feature("Customer Onboarding Lifecycle")
public class CustomerOnboardingApiTest {

    private CreateCustomerApi customerApi;
    private Faker faker;

    @BeforeMethod
    public void setup() {
        customerApi = new CreateCustomerApi();
        faker = new Faker();
    }

    private void ensureSetup() {
        if (faker == null) faker = new Faker();
        if (customerApi == null) customerApi = new CreateCustomerApi();
    }

    @Test(groups = {"smoke", "regression", "single-customer", "pair-customer-vpa", "e2e"}, description = "Verify Customer Creation")
    @Description("Creates a new Customer using the dynamically generated Org and Program IDs.")
    public void testCreateCustomer(ITestContext context) {
        ensureSetup();
        // ==========================================
        // 1. RETRIEVE IDs (Primary: Context, Fallback: Config)
        // ==========================================
        String extractedOrgId = (String) context.getAttribute("orgId");
        if (extractedOrgId == null) {
            System.out.println("⚠️ sharedOrgId not found in Context. Falling back to config.properties...");
            extractedOrgId = ConfigManager.getProperty("existing.org.id");
        }
        Assert.assertNotNull(extractedOrgId, "The extractedOrgId is null! Ensure Organization test passed.");

        String sharedProgramId = (String) context.getAttribute("cardProgramId");
        if (sharedProgramId == null) {
            System.out.println("⚠️ sharedProgramId not found in Context. Falling back to config.properties...");
            sharedProgramId = ConfigManager.getProperty("existing.program.id");
        }
        Assert.assertNotNull(sharedProgramId, "The sharedProgramId is null! Ensure Program test passed.");

        // ==========================================
        // 2. GENERATE FAKER DATA FOR CUSTOMER
        // ==========================================
        String fullName = faker.name().firstName() + " " + faker.name().lastName();
        String gender = faker.options().option("M", "F");
        String mobile = "919" + faker.number().digits(9);
        String email = faker.internet().emailAddress();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateOfBirth = sdf.format(faker.date().birthday(18, 60));

        // ==========================================
        // 3. ASSEMBLE PAYLOAD
        // ==========================================
        CustomerCreationRequest payload = new CustomerCreationRequest(
                extractedOrgId,
                sharedProgramId,
                fullName,
                gender,
                dateOfBirth,
                email,
                mobile
        );

        // ==========================================
        // 4. SEND API REQUEST
        // ==========================================
        Response response = customerApi.createcustomer(payload);

        System.out.println("=== CREATE CUSTOMER RESPONSE ===");
        response.prettyPrint();

        // ==========================================
        // 5. ASSERTIONS
        // ==========================================
        Assert.assertEquals(response.getStatusCode(), 200, "Verify HTTP status code is 200");

        String message = response.jsonPath().getString("message");
        String internalCode = response.jsonPath().getString("code");
        String accountStatus = response.jsonPath().getString("customerAccountStatus");
        String accId = response.jsonPath().getString("accId");
        String customerId = response.jsonPath().getString("customerId");
        // Masked account number from create customer response (for VPA flow)
        String maskedAccountNumber = response.jsonPath().getString("maskedAccountNumber");
        if (maskedAccountNumber == null || maskedAccountNumber.isEmpty()) {
            maskedAccountNumber = response.jsonPath().getString("masked_account_number");
        }

        Assert.assertEquals(message, "Customer Account created.", "Validate success message");
        Assert.assertEquals(internalCode, "00", "Validate internal success code is 00");
        Assert.assertEquals(accountStatus, "INACTIVE", "Verify initial account status is INACTIVE");

        Assert.assertNotNull(customerId, "Verify customerId is generated");
        Assert.assertNotNull(accId, "Verify accId (Account ID) is generated");

        // ==========================================
        // 6. PERSISTENCE (for downstream tests e.g. VPA)
        // ==========================================
        context.setAttribute("sharedCustomerId", customerId);
        ConfigManager.setProperty("existing.customer.id", customerId);
        context.setAttribute("sharedAccountId", accId);
        ConfigManager.setProperty("existing.account.id", accId);
        context.setAttribute("customerName", fullName);
        context.setAttribute("customerMobile", mobile);
        ConfigManager.setProperty("existing.customer.name", fullName);
        ConfigManager.setProperty("existing.customer.mobile", mobile);
        if (maskedAccountNumber != null && !maskedAccountNumber.isEmpty()) {
            context.setAttribute("maskedAccountNumber", maskedAccountNumber);
            ConfigManager.setProperty("existing.masked.account.number", maskedAccountNumber);
        }

        System.out.println("✅ Customer creation complete. ID saved: " + customerId);

        // ==========================================
        // 7. KYC UPDATE
        // ==========================================
        String expiry = java.time.LocalDate.now().plusMonths(12).toString();
        CustomerKYC Kycpayload = new CustomerKYC(mobile, "FYP_FULL_KYC", "COMPLETED", expiry, "DIGITAL", "FYP");
        Response Kycresponse = customerApi.CustomerKYC(Kycpayload);

        System.out.println("=== CUSTOMER KYC RESPONSE ===");
        Kycresponse.prettyPrint();

        String kycmessage = Kycresponse.jsonPath().getString("message");
        Assert.assertEquals(kycmessage, "Customer KYC updated.", "Validate success message");

        // Persist customer mobile from KYC request for VPA flow
        String customerMobileFromKyc = Kycpayload.getMobile();
        if (customerMobileFromKyc != null && !customerMobileFromKyc.isEmpty()) {
            context.setAttribute("customerMobile", customerMobileFromKyc);
            ConfigManager.setProperty("existing.customer.mobile", customerMobileFromKyc);
        }

        // ==========================================
        // 8. ACCOUNT LOAD
        // ==========================================
        // ==========================================
        // 8. ACCOUNT LOAD
        // ==========================================
        String refId = faker.number().digits(10);

        // 1. Fetch the App ID (Wallet ID) from your config.properties
        // Make sure the key matches exactly what you have in your properties file!
        String appId = ConfigManager.getProperty("existing.app.id");
        Assert.assertNotNull(appId, "App ID is missing from config.properties!");

        // 2. Put the fetched App ID into the Map as the key
        Map<String, Double> appAmountMap = new HashMap<>();
        appAmountMap.put(appId, 100000.0); // Notice appId is NOT in quotes

        // 3. Assemble the payload
        CustomerAccountLoadRequest accountLoadPayload = new CustomerAccountLoadRequest(
                accId,
                extractedOrgId,
                refId,
                "ORG_FUND",
                "Amount loaded to wallet for testing",
                appAmountMap
        );

        // 4. Send the request
        Response accountLoadResponse = customerApi.CustomerAccountLoad(accountLoadPayload);

        System.out.println("=== CUSTOMER ACCOUNT LOAD RESPONSE ===");
        accountLoadResponse.prettyPrint();

        Assert.assertEquals(accountLoadResponse.getStatusCode(), 200, "Verify Account Load status code is 200");

    }
}
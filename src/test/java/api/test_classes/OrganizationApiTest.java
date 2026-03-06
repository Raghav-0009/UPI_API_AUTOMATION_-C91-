package api.test_classes;

import api.endpoints.OrganizationApi;
import api.requests.OrgApprovalRequest;
import api.requests.OrgMoneyLoad;
import api.requests.OrganizationRequest;
import com.github.javafaker.Faker;
import config.ConfigManager; // <-- This import makes the red line go away!
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import config.ConfigFlushListener;

@Listeners(ConfigFlushListener.class)
@Feature("Organization Management Lifecycle")
public class OrganizationApiTest {

    private OrganizationApi organizationApi;
    private Faker faker;

    @BeforeMethod
    public void setup() {
        organizationApi = new OrganizationApi();
        faker = new Faker();
    }

    private void ensureSetup() {
        if (faker == null) faker = new Faker();
        if (organizationApi == null) organizationApi = new OrganizationApi();
    }

    //@Test(description = "Verify Create, Approve, and Load Money Flow")
    @Test(groups = {"regression", "single-org", "pair-org-program", "e2e"}, description = "Verify Customer Creation with Invalid Email")
    @Description("Creates an Org, saves ID to config.properties, sends for approval, and loads money.")
    public void testCreateAndApproveOrg(ITestContext context) {
        ensureSetup();
        // ==========================================
        // 1. DATA PREPARATION
        // ==========================================
        String orgName = "Fyp " + faker.name().fullName() + " Pvt Ltd";
        String randomMobile = "919" + faker.number().digits(9);
        String randomPinCode = "1" + faker.number().digits(5);
        String randomIssuerCode = "FYP";
        String randomOrgId = "ORG" + faker.number().digits(10);

        String randomPan = faker.regexify("[A-Z]{5}[0-9]{4}[A-Z]{1}");
        String randomCin = faker.bothify("L#####??####PTC######");
        String randomGst = faker.regexify("[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}");
        String randomTan = faker.regexify("[A-Z]{4}[0-9]{5}[A-Z]{1}");

        OrganizationRequest.Org orgObj = new OrganizationRequest.Org(orgName, orgName, "PRIVATE", orgName, null);
        OrganizationRequest.Admin adminObj = new OrganizationRequest.Admin(faker.name().fullName(), randomMobile, faker.internet().emailAddress());

        // Ensure walletBased is true so Customer Creation doesn't fail later!
        OrganizationRequest.Issuer issuerObj = new OrganizationRequest.Issuer(randomIssuerCode, faker.number().digits(12), "SBIN0002998", "CLIENT" + faker.number().digits(3), "Physical", "Virtual", "SAVING_ACCOUNT");

        OrganizationRequest.Address addrObj = new OrganizationRequest.Address("REGISTERED_ADDRESS", faker.address().streetAddress(), "ABC", "Mumbai", "IND", randomPinCode, "MAHARASHTRA", "Landmark");

        OrganizationRequest.Document doc1 = new OrganizationRequest.Document(faker.internet().uuid(), "CIN", randomCin, "", "IND", randomIssuerCode, randomOrgId, null);
        OrganizationRequest.Document doc2 = new OrganizationRequest.Document(faker.internet().uuid(), "PAN", randomPan, "", "IND", randomIssuerCode, randomOrgId, null);
        OrganizationRequest.Document doc3 = new OrganizationRequest.Document(null, "GST_CERT", randomGst, "", "IND", null, null, null);
        OrganizationRequest.Document doc4 = new OrganizationRequest.Document(null, "TAN", randomTan, "", "IND", null, null, null);
        OrganizationRequest.Document doc5 = new OrganizationRequest.Document(null, "LOGO_PATH", "logo_" + faker.number().digits(5), "https://card91-stag-docs.s3.ap-south-1.amazonaws.com/SANDBOX/dummy.png", "IND", null, null, "Screenshot1.png");

        OrganizationRequest createPayload = new OrganizationRequest(orgObj, adminObj, Arrays.asList(issuerObj), Arrays.asList(addrObj), Arrays.asList(doc1, doc2, doc3, doc4, doc5), true);

        // ==========================================
        // 2. CREATE ORGANIZATION
        // ==========================================
        System.out.println("🚀 Executing Create Organization...");
        Response createRes = organizationApi.createOrganization(createPayload);
        createRes.prettyPrint();

        Assert.assertEquals(createRes.getStatusCode(), 201, "❌ Organization Creation API Failed!");

        String extractedOrgId = createRes.jsonPath().getString("orgId");
        Assert.assertNotNull(extractedOrgId, "❌ Extraction Failed! No 'orgId' found.");

        // ---> SAVE ID TO MEMORY AND CONFIG FILE <---
        context.setAttribute("sharedOrgId", extractedOrgId);
        ConfigManager.setProperty("existing.org.id", extractedOrgId);

        // ==========================================
        // 3. APPROVE ORGANIZATION
        // ==========================================
        System.out.println("🚀 Executing Approve Organization for ID: " + extractedOrgId);
        OrgApprovalRequest approvalPayload = new OrgApprovalRequest(extractedOrgId, "ORG", "FYP");
        Response approvalRes = organizationApi.approveOrganization(approvalPayload);
        Assert.assertEquals(approvalRes.getStatusCode(), 200, "❌ Organization Approval Failed!");

        // ==========================================
        // 4. LOAD MONEY
        // ==========================================
        System.out.println("🚀 Executing Load Money...");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String transferDate = sdf.format(new Date());
        OrgMoneyLoad moneyLoadPayload = new OrgMoneyLoad(extractedOrgId, "FYP", "UTR" + faker.number().digits(10), transferDate, "IMPS", "900000");

        Response moneyLoadRes = organizationApi.loadMoney(moneyLoadPayload);
        Assert.assertEquals(moneyLoadRes.getStatusCode(), 200, "❌ Money Load Failed!");

        System.out.println("✅ Organization Lifecycle Complete! Org ID " + extractedOrgId + " is saved to config.");
    }
}
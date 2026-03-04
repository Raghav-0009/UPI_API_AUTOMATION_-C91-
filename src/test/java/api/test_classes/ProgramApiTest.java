package api.test_classes;

import api.endpoints.ProgramApi;
import api.requests.ProgramCreationApproval;
import api.requests.ProgramCreationRequest;
import api.requests.ProgramWalletCreationRequest;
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

import java.util.ArrayList;
import config.ConfigFlushListener;

@Listeners(ConfigFlushListener.class)
@Feature("Organization Program")
public class ProgramApiTest {

    private ProgramApi programApi;
    private Faker faker;

    @BeforeMethod
    public void setup() {
        programApi = new ProgramApi();
        faker = new Faker();
    }

    private void ensureSetup() {
        if (faker == null) faker = new Faker();
        if (programApi == null) programApi = new ProgramApi();
    }

    @Test(groups = {"regression", "single-program", "pair-org-program", "e2e"}, description = "Verify Create Program and Wallet Creation")
    @Description("Creates a Program, approves it, and then creates a Program Wallet.")
    public void testCreateandApproveProgram(ITestContext context) {
        ensureSetup();
        // 1. RETRIEVE ORG ID
        String sharedOrgId = (String) context.getAttribute("sharedOrgId");
        if (sharedOrgId == null) {
            sharedOrgId = ConfigManager.getProperty("existing.org.id");
        }
        Assert.assertNotNull(sharedOrgId, "The sharedOrgId is null!");

        // 2. ASSEMBLE PROGRAM PAYLOAD
        String programName = faker.commerce().productName();
        ProgramCreationRequest.RulesJson rulesJson = new ProgramCreationRequest.RulesJson("1", "allow", new ArrayList<>());

        ProgramCreationRequest payload = new ProgramCreationRequest(
                sharedOrgId, programName, "240620202503290ID1ISP5432453", "", "",
                false, false, false, false, rulesJson, null, true, 2
        );

        // 3. SEND CREATE REQUEST
        Response response = programApi.createProgram(payload);
        Assert.assertEquals(response.getStatusCode(), 200);
        String programId = response.jsonPath().getString("cardProgramId");

        context.setAttribute("sharedProgramId", programId);
        ConfigManager.setProperty("existing.program.id", programId);


        // 4. APPROVE PROGRAM
        ProgramCreationApproval approvalPayload = new ProgramCreationApproval(programId, "CARD_PROGRAM");
        Response approvalResponse = programApi.approveProgram(approvalPayload);
        Assert.assertEquals(approvalResponse.getStatusCode(), 200);

        // 5. WALLET CREATION
        System.out.println("🚀 Starting Wallet Creation for Program: " + programId);

        String walletType = "PREPAID";
        ProgramWalletCreationRequest.RulesJson walletRules = new ProgramWalletCreationRequest.RulesJson(
                "1", "allow", walletType, new ArrayList<>(), new ArrayList<>()
        );

        ProgramWalletCreationRequest walletRequest = new ProgramWalletCreationRequest(
                "ALLOW",             // splitTxn
                true,                // allowWalletToLink
                sharedOrgId,         // orgId
                true,                // allowCustomerMoneyLoad
                sharedOrgId,         // ledgerOrgId
                faker.name().firstName() + " " + walletType, // name
                "Automated Wallet Description",              // description
                walletType,          // balanceType
                null,                // startingBalance
                null,                // startingBalanceValidityPeriod
                false,               // closedLoop
                programId,           // cardProgramId
                walletRules          // rulesJson
        );

        // Assuming your ProgramApi class has a method: public Response createProgramWallet(ProgramWalletCreationRequest request)
        Response walletResponse = programApi.createProgramWallet(walletRequest);

        System.out.println("=== WALLET CREATION RESPONSE ===");
        walletResponse.prettyPrint();
        Assert.assertEquals(walletResponse.getStatusCode(), 200, "Verify Wallet Creation status code");

        String appId=walletResponse.jsonPath().getString("appId");
        context.setAttribute("sharedappId", appId);
        ConfigManager.setProperty("existing.app.id", appId);
        System.out.println("✅ Program and Wallet Lifecycle Complete.");
    }
}
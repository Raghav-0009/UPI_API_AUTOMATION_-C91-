package api.endpoints;

import api.requests.ProgramCreationApproval;
import api.requests.ProgramCreationRequest;
import api.requests.ProgramWalletCreationRequest;
import config.ConfigManager;
import config.TokenManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ProgramApi {
    private static final String BASE_URL = ConfigManager.getBaseUrl();
    private static final String CREATE_PROGRAM_ENDPOINT = "/issuance/v1/orgs/cardPrograms";
    private static final String APPROVE_PROGRAM_ENDPOINT = "/issuance/v1/issuer/approvals";
    private static final String CREATE_PROGRAM_WALLET ="/issuance/v1/orgs/cardPrograms/wallets";

    private RequestSpecification getRequestSpec() {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .log().all()
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + TokenManager.getToken());
    }

    @Step("Create Program")
    public Response createProgram(ProgramCreationRequest payload) {
        return getRequestSpec().body(payload).when().post(CREATE_PROGRAM_ENDPOINT).then().extract().response();
    }

    @Step("Approve Program")
    public Response approveProgram(ProgramCreationApproval payload) {
        return getRequestSpec().body(payload).when().post(APPROVE_PROGRAM_ENDPOINT).then().extract().response();
    }

    @Step("Create Wallet")
    public Response createProgramWallet(ProgramWalletCreationRequest payload) {
        return getRequestSpec().body(payload).when().post(CREATE_PROGRAM_WALLET).then().extract().response();
    }
}

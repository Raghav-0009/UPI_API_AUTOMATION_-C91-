package api.endpoints;

import api.requests.OrganizationRequest;
import api.requests.OrgApprovalRequest;
import api.requests.OrgMoneyLoad;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import config.ConfigManager;
import config.TokenManager;

public class OrganizationApi {

    private static final String BASE_URL = ConfigManager.getBaseUrl();
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();

    // Define all the endpoints for Organization actions
    private static final String SAVE_ORG_URL = "/issuance/v1/orgs/primary/saveOrgDetails";
    private static final String APPROVE_ORG_URL = "/issuance/v1/issuer/approvals";
    private static final String LOAD_MONEY_URL = "/issuance/v1/orgs/money/load";

    // Reusable base request setup (log only on failure for faster runs; set log.requests=true in config for full logs)
    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .filter(ALLURE_FILTER)
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + TokenManager.getToken());
        return "true".equalsIgnoreCase(ConfigManager.getProperty("log.requests")) ? spec.log().all() : spec.log().ifValidationFails();
    }

    @Step("Create Organization")
    public Response createOrganization(OrganizationRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(SAVE_ORG_URL)
                .then()
                .extract().response();
    }

    @Step("Approve Organization")
    public Response approveOrganization(OrgApprovalRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(APPROVE_ORG_URL)
                .then()
                .extract().response();
    }

    @Step("Load Money to Organization")
    public Response loadMoney(OrgMoneyLoad payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(LOAD_MONEY_URL)
                .then()
                .extract().response();
    }
}
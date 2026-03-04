package api.endpoints;

import api.requests.CustomerAccountLoadRequest;
import api.requests.CustomerCreationRequest;
import api.requests.CustomerKYC;
import config.ConfigManager;
import config.TokenManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;


public class CreateCustomerApi {

    private static final String BASE_URL = ConfigManager.getBaseUrl();
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();
    // Define all the endpoints for Customer actions
    private static final String CREATE_CUSTOMER_URL = "/issuance/v1/orgs/customers";
    private static final String CUSTOMER_KYC_URL = "/issuance/v1/customers/updateKYC";
    private static final String CUSTOMER_ACC_LOAD = "/issuance/v1/customers/accounts/load";

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .filter(ALLURE_FILTER)
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + TokenManager.getToken());
        return "true".equalsIgnoreCase(ConfigManager.getProperty("log.requests")) ? spec.log().all() : spec.log().ifValidationFails();
    }

    @Step("Customer Onboarding")
    public Response createcustomer(CustomerCreationRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(CREATE_CUSTOMER_URL)
                .then()
                .extract().response();
    }
    @Step("Customer KYC")
    public Response CustomerKYC(CustomerKYC payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(CUSTOMER_KYC_URL)
                .then()
                .extract().response();
    }
    @Step("Customer Account load")
    public Response CustomerAccountLoad(CustomerAccountLoadRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(CUSTOMER_ACC_LOAD)
                .then()
                .extract().response();
    }

}

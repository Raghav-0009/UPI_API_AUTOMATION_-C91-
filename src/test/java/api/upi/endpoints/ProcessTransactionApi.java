package api.upi.endpoints;

import api.upi.requests.ProcessTransactionRequest;
import config.ConfigManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ProcessTransactionApi {

    private static final String BASE_URL = ConfigManager.getAppBaseUrl();
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();
    private static final String TXN_PROCESS_URL = "/app/v1/txn/process";

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .filter(ALLURE_FILTER)
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + ConfigManager.getVpaJwtToken());
        return spec.log().all();
    }

    @Step("Process Transaction")
    public Response processTransaction(ProcessTransactionRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(TXN_PROCESS_URL)
                .then()
                .log().all()
                .extract().response();
    }
}

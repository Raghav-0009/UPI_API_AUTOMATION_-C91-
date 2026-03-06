package api.upi.endpoints;

import api.upi.requests.ResponseFetchRequest;
import config.ConfigManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Endpoint for POST /app/v1/response/fetch - fetches async response by action and messageId.
 */
public class ResponseFetchApi {

    private static final String BASE_URL = ConfigManager.getAppBaseUrl();
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();
    private static final String RESPONSE_FETCH_URL = "/app/v1/response/fetch";

    private RequestSpecification getRequestSpec() {
        //return RestAssured.given()
        RequestSpecification spec=RestAssured.given()
                .filter(ALLURE_FILTER)
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + ConfigManager.getVpaJwtToken());
                return spec.log().all();
    }

    @Step("Fetch response for action")
    public Response fetchResponse(ResponseFetchRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(RESPONSE_FETCH_URL)
                .then()
                .log().all()
                .extract().response();
    }
}

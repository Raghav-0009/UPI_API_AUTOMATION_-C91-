package api.upi.endpoints;

import api.upi.requests.VpaCreateRequest;
import config.ConfigManager;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class VpaApi {

    private static final String BASE_URL = ConfigManager.getAppBaseUrl();
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();
    private static final String VPA_CREATE_URL = "/app/v1/vpa/create";

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .filter(ALLURE_FILTER)
                .baseUri(BASE_URL)
                .contentType("application/json")
                .header("Authorization", "Bearer " + ConfigManager.getVpaJwtToken());
        return spec.log().all();
    }

    @Step("Create VPA")
    public Response createVpa(VpaCreateRequest payload) {
        return getRequestSpec()
                .body(payload)
                .when()
                .post(VPA_CREATE_URL)
                .then()
                .log().all()
                .extract().response();
    }
}

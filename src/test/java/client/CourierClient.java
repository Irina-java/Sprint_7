package client;

import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;

public class CourierClient {

    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    @Step
    public Response create(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(BASE_URI + "/api/v1/courier");
    }

    @Step
    public Response login(Credentials credentials) {
        return given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post(BASE_URI + "/api/v1/courier/login");
    }

    @Step
    public Response delete(int id) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(BASE_URI + "/api/v1/courier/" + id);
    }
@Step
    public  Response deleteWithoutId() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(BASE_URI + "/api/v1/courier/");
    }
}

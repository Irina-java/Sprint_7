package client;

import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;

public class CourierClient {

    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    @Step("Создание курьера")
    public Response create(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(BASE_URI + "/api/v1/courier");
    }

    @Step("Авторизация курьера")
    public Response login(Credentials credentials) {
        return given()
                .header("Content-type", "application/json")
                .body(credentials)
                .when()
                .post(BASE_URI + "/api/v1/courier/login");
    }

    @Step("Удаление курьера по id")
    public Response delete(int id) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(BASE_URI + "/api/v1/courier/" + id);
    }
@Step("Удаление курьера без id")
    public  Response deleteWithoutId() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(BASE_URI + "/api/v1/courier/");
    }
}

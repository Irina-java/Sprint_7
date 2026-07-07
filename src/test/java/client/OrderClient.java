package client;

import io.restassured.response.Response;
import model.Order;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;

public class OrderClient {

private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

@Step
    public Response create(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post(BASE_URI + "/api/v1/orders");
    }

    @Step
    public Response getOrders() {
        return given()
                .get(BASE_URI + "/api/v1/orders");
    }

    @Step
    public Response acceptOrder(int courierId, int orderId) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("courierId", courierId)
                .when()
                .put(BASE_URI + "/api/v1/orders/accept/" + orderId);
    }

    @Step
    public Response getOrderByTrack(int track) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("t", track)
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step
    public Response getOrderWithoutTrack() {
        return given()
                .header("Content-type", "application/json")
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step
    public Response getOrderByNonexistentTack(int track) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("t", track)
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step
    public Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .put(BASE_URI + "/api/v1/orders/accept/" + orderId);
    }
}

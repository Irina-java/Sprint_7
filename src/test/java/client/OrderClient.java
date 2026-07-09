package client;

import io.restassured.response.Response;
import model.Order;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;

public class OrderClient {

private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

@Step("Сщздание заказа")
    public Response create(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post(BASE_URI + "/api/v1/orders");
    }

    @Step("Получение списка заказа")
    public Response getOrders() {
        return given()
                .get(BASE_URI + "/api/v1/orders");
    }

    @Step("Принятие заказа курьером")
    public Response acceptOrder(int courierId, int orderId) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("courierId", courierId)
                .when()
                .put(BASE_URI + "/api/v1/orders/accept/" + orderId);
    }

    @Step("Получение заказа по треку")
    public Response getOrderByTrack(int track) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("t", track)
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step("Получение заказа без трека")
    public Response getOrderWithoutTrack() {
        return given()
                .header("Content-type", "application/json")
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step("Получение заказа по несуществующему треку")
    public Response getOrderByNonexistentTack(int track) {
        return given()
                .header("Content-type", "application/json")
                .queryParam("t", track)
                .get(BASE_URI + "/api/v1/orders/track");
    }

    @Step("Принятие заказа без id курьера")
    public Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .put(BASE_URI + "/api/v1/orders/accept/" + orderId);
    }
}

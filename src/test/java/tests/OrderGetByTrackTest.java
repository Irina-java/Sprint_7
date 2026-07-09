package tests;

import client.OrderClient;
import io.restassured.response.Response;
import model.Order;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.apache.http.HttpStatus;

public class OrderGetByTrackTest {

    @DisplayName("Получение заказа по треку")
    @Description("Проверяем, что по номеру трека можно получить объект заказа")
    @Test
    public void getOrderByTrackReturnsOrder() {
        // Проверка:
        // - успешный запрос возвращает объект с заказом.

        Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});
        OrderClient orderClient = new OrderClient();

        Response createResponse = orderClient.create(order);
        int track = createResponse.path("track");

        Response response = orderClient.getOrderByTrack(track);
        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertNotNull(response.path("order"));
    }

    @DisplayName("Нельзя получить заказ без трека")
    @Description("Проверяем, что запрос без номера трека возвращает ошибку")
    @Test
    public void getOrderWithoutTrackReturnsError() {
        // Проверка:
        // - запрос без номера заказа возвращает ошибку.

        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrderWithoutTrack();
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для поиска", response.path("message"));
    }

    @DisplayName("Нелья получить заказ по несуществующему треку")
    @Description("Проверяем, что заказ с несуществующим номером трка возвращает ошибку")
    @Test
    public void getOrderNonexistentTrackReturnsError() {
        // Проверка:
        // - запрос с несуществующим номером заказа возвращает ошибку.
        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrderByNonexistentTack(999999999);
        assertEquals(HttpStatus.SC_NOT_FOUND, response.statusCode());
        assertEquals("Заказ не найден", response.path("message"));
    }
}
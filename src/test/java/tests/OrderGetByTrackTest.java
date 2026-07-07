package tests;

import client.OrderClient;
import io.restassured.response.Response;
import model.Order;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class OrderGetByTrackTest {

    @Test
    public void getOrderByTrackReturnsOrder() {
        // Проверка:
        // - успешный запрос возвращает объект с заказом.

        Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});
        OrderClient orderClient = new OrderClient();

        Response createResponse = orderClient.create(order);
        int track = createResponse.path("track");

        Response response = orderClient.getOrderByTrack(track);
        assertEquals(200, response.statusCode());
        assertNotNull(response.path("order"));
    }

    @Test
    public void getOrderWithoutTrackReturnsError() {
        // Проверка:
        // - запрос без номера заказа возвращает ошибку.

        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrderWithoutTrack();
        assertEquals(400, response.statusCode());
    }

    @Test
    public void getOrderNonexistentTrackReturnsError() {
        // Проверка:
        // - запрос с несуществующим номером заказа возвращает ошибку.
        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrderByNonexistentTack(999999999);
        assertEquals(404, response.statusCode());
    }
}
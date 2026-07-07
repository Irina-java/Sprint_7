package tests;

import client.CourierClient;
import org.junit.Test;
import client.OrderClient;
import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import model.Order;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.After;

public class OrderAcceptTest {

private int courierId;

    @Test
    public void orderCanBeAccepted() {
        // Проверка:
        // - успешный запрос принятия заказа возвращает ok: true.

        String login = "irina_accept_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");

        Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});

        OrderClient orderClient = new OrderClient();

        Response createresponse = orderClient.create(order);
        int track = createresponse.path("track");

        Response orderresponse =orderClient.getOrderByTrack(track);
        int orderId = orderresponse.path("order.id");

        Response acceptResponse = orderClient.acceptOrder(courierId, orderId);
        assertEquals(200, acceptResponse.statusCode());
        assertTrue(acceptResponse.path("ok"));
        }

        @Test
        public void orderCannotBeAcceptedWithoutCourierId() {
            // Проверка:
            // - если не передать id курьера, запрос возвращает ошибку.

            Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});
            OrderClient orderClient = new OrderClient();

            Response createResponse = orderClient.create(order);
            int track = createResponse.path("track");

            Response orderresponse =orderClient.getOrderByTrack(track);
            int orderId = orderresponse.path("order.id");

            Response response = orderClient.acceptOrderWithoutCourierId(orderId);
            assertEquals(400, response.statusCode());
        }

        @Test
        public void orderCannotBeAcceptWithWrongCourierId() {
        // Проверка:
        // - если передать неверный id курьера, запрос вернет ошибку.

            Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});
            OrderClient orderClient = new OrderClient();

            Response createResponse = orderClient.create(order);
            int track = createResponse.path("track");

            Response orderresponse =orderClient.getOrderByTrack(track);
            int orderId = orderresponse.path("order.id");

            Response response = orderClient.acceptOrder(999999, orderId);
            assertEquals(404, response.statusCode());
        }

        @Test
        public void orderCannotBeAcceptedWithWrongOrderId() {
        // Проверка:
        // - если передать несуществующий id заказа, запро вернет ошибку.

            String login = "irina_accept_" + System.currentTimeMillis();

            Courier courier = new Courier(login, "1234", "Ирина");
            CourierClient courierClient = new CourierClient();
            courierClient.create(courier);

            Credentials credentials = new Credentials(login, "1234");
            Response loginResponse = courierClient.login(credentials);
            courierId = loginResponse.path("id");

            OrderClient orderClient = new OrderClient();

            Response response = orderClient.acceptOrder(courierId, 999999999);
            assertEquals(404, response.statusCode());
        }

        @After
    public void deleteCourier() {
        CourierClient courierClient = new CourierClient();
        courierClient.delete(courierId);
        }
    }


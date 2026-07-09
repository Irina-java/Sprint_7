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
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Before;
import org.apache.http.HttpStatus;

public class OrderAcceptTest {

    private int courierId;
    private String login;
    private CourierClient courierClient;

    @Before
    public void setUp() {
        login = "irina_accept_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");
    }

    @DisplayName("Принятие заказа курьером")
    @Description("Проверяем, что существующий курьер может принять существующий заказ")
    @Test
    public void orderCanBeAccepted() {
        // Проверка:
        // - успешный запрос принятия заказа возвращает ok: true.

        Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", new String[]{"BLACK"});

        OrderClient orderClient = new OrderClient();

        Response createresponse = orderClient.create(order);
        int track = createresponse.path("track");

        Response orderresponse =orderClient.getOrderByTrack(track);
        int orderId = orderresponse.path("order.id");

        Response acceptResponse = orderClient.acceptOrder(courierId, orderId);
        assertEquals(HttpStatus.SC_OK, acceptResponse.statusCode());
        assertTrue(acceptResponse.path("ok"));
        }

        @DisplayName("Нелья принять заказ без id курьера")
        @Description("Проверяем, что при отсутствии id курьера возвращается ошибка")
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
            assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
            assertEquals("Недостаточно данных для поиска", response.path("message"));
        }

        @DisplayName("Нельзя принять заказ с неверным id курьера")
        @Description("Прооверяем, что при передачи несуществующего id курьера возвращается ошибка")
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
            assertEquals(HttpStatus.SC_NOT_FOUND, response.statusCode());
            assertEquals("Курьера с таким id не существует", response.path("message"));
        }

        @DisplayName("Нельзя принять заказ с неверным id заказа")
        @Description("Проверяем,  что при передачи несуществующего id заказа возвращается ошибка")
        @Test
        public void orderCannotBeAcceptedWithWrongOrderId() {
        // Проверка:
        // - если передать несуществующий id заказа, запрос вернет ошибку.

            OrderClient orderClient = new OrderClient();

            Response response = orderClient.acceptOrder(courierId, 999999999);
            assertEquals(HttpStatus.SC_NOT_FOUND, response.statusCode());
            assertEquals("Заказа с таким id не существует", response.path("message"));
        }

    @After
    public void deleteCourier() {
        if (courierId !=0) {
            CourierClient courierClient = new CourierClient();
            courierClient.delete(courierId);
        }
        }
    }


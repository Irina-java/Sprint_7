package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import model.Credentials;
import org.junit.After;

public class CourierCreateTest {

    private int courierId;

    @Test
    public void courierCanBeCreated() {
        // Проверка: курьера можно создать.
        // Дополнительно проверяется:
        // - запрос возвращает код 201;
        // - успешный запрос возвращает ok: true.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);

        assertEquals(201, response.statusCode());
        assertTrue(response.path("ok"));

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");
    }

    @Test
    public void twoSameCouriersCannotBeCreated() {
        // Проверка: нельзя создать двух одинаковых курьеров.
        // Дополнительно проверяется:
        // - запрос возврящает код 409.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        Response firstResponse = courierClient.create(courier);
        assertEquals(201, firstResponse.statusCode());

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");

        Response secondResponse = courierClient.create(courier);
        assertEquals(409, secondResponse.statusCode());
    }

    @Test
    public  void courierCannotBeCreatedWithoutLogin() {
        // Проверка: если не передать login,
        // запрос возвращает ошибку.
        // Дополнительно проверяется:
        // - код ответа 400.

        Courier courier = new Courier(null, "1234", "Ирина" );
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);
        assertEquals(400, response.statusCode());
    }

    @Test
    public void courierCannotBeCreatedWithoutPassword() {
        // Проверка: если не передать password,
        // запрос возвращает ошибку.
        // Дополнительно проверяется:
        // - код ответа 400.

        Courier courier = new Courier("irina_test_" + System.currentTimeMillis(), null, "Ирина");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);
        assertEquals(400, response.statusCode());
    }

    @Test
    public void successfulCreateCourierReturnOkTrue() {
        // Проверка: успешный запрос возвращает ok: true.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);
        assertTrue(response.path("ok"));

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");
    }

    @After
    public void deleteCourier() {
        CourierClient courierClient = new CourierClient();
        courierClient.delete(courierId);
    }
}

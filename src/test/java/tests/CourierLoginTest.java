package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CourierLoginTest {
    private int courierId;

    @Test
    public void courierCanLogin() {
        // Проверка:
        // - курьер может авторизоваться:
        // - успешный запрос возвращает  id.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        Response createResponse = courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        assertEquals(200, loginResponse.statusCode());

        courierId = loginResponse.path("id");
        assertNotNull(courierId);

    }

    @Test
    public void courierCannotLoginWithoutLogin() {
        // Проверка:
        // - для авторизации нужно передать все обязательные поля;
        // - если отсутствует логин, запрос возвращает ошибку.

        Credentials credentials = new Credentials(null, "1234");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.login(credentials);
        assertEquals(400, response.statusCode());
    }

    @Test
    public void courierCannotLoginWithoutPassword() {
        // Проверка:
        // - для авторизации нужно передать все обязательные поля;
        // - если отсутствует пароль, запрос возвращает ошибку.
        // Примечание:
        // Фактически стенд возвращает статус 504 вместо ожидаемого 400.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, null);

        Response response = courierClient.login(credentials);
        assertEquals(400, response.statusCode());

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");
    }

    @Test
    public void courierCannotLoginWithWrongLogin() {
        // Проверка:
        // - система возвращает ошибку,
        // - если указан не верный логин.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login + "_wrong", "1234");

        Response loginResponse = courierClient.login(credentials);
        assertEquals(404, loginResponse.statusCode());

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");

    }

    @Test
    public void courierCannotLoginWithWrongPassword() {
        // Проверка:
        // - система возвращает ошибку,
        // - если указан не верный пароль.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "4321");

        Response response = courierClient.login(credentials);
        assertEquals(404,response.statusCode());

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");
    }

    @Test
    public void courierCannotLoginWithNonExistentUser() {
        // Проверка:
        // авторизация под несуществующим пользователем
        // возвращает ошибку.

        CourierClient courierClient = new CourierClient();

        Credentials credentials = new Credentials("nonexisten_" + System.currentTimeMillis(), "1234");

        Response response = courierClient.login(credentials);
        assertEquals(404,response.statusCode());
    }

    @Test
    public void successfulLoginReturnsId() {
        // Проверка:
        // - успешная авторизация
        // возвращает id курьераю

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");

        Response response = courierClient.login(credentials);
        assertEquals(200, response.statusCode());
        assertNotNull(response.path("id"));

        courierId = response.path("id");
    }

    @After
    public void deleteCourier() {
        CourierClient courierClient = new CourierClient();
        courierClient.delete(courierId);
    }
}

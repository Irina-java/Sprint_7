package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Before;
import org.apache.http.HttpStatus;

public class CourierLoginTest {
    private int courierId;
    private String login;
    private CourierClient courierClient;

    @Before
    public void setUp() {
        login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        courierClient = new CourierClient();
        courierClient.create(courier);
    }

    @DisplayName("Авторизация курьера")
    @Description("Проверяем, что курьер может успешно авторизоваться и возвращается id")
    @Test
    public void courierCanLogin() {
        // Проверка:
        // - курьер может авторизоваться:
        // - успешный запрос возвращает  id.

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_OK, loginResponse.statusCode());

        courierId = loginResponse.path("id");
        assertNotNull(courierId);

    }

    @DisplayName("Нельзя авторизоваться без логина")
    @Description("Проверяем, что при отсутствии логина авторизация завершается ошибкой")
    @Test
    public void courierCannotLoginWithoutLogin() {
        // Проверка:
        // - для авторизации нужно передать все обязательные поля;
        // - если отсутствует логин, запрос возвращает ошибку.

        Credentials credentials = new Credentials(null, "1234");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для входа", response.path("message"));
    }

    @DisplayName("Нельзя авторизоваться без пароля")
    @Description("Проверяем, что при отсутствии пароля авторизация завершается ошибкой")
    @Test
    public void courierCannotLoginWithoutPassword() {
        // Проверка:
        // - для авторизации нужно передать все обязательные поля;
        // - если отсутствует пароль, запрос возвращает ошибку.
        // Примечание:
        // Фактически стенд возвращает статус 504 вместо ожидаемого 400.

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, null);

        Response response = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для входа", response.path("message"));

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");
    }

    @DisplayName("Нелья авторизоваться с неверным логином")
    @Description("Проверяем, что при неверном логине возвраящается ошибка авторизации")
    @Test
    public void courierCannotLoginWithWrongLogin() {
        // Проверка:
        // - система возвращает ошибку,
        // - если указан не верный логин.

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login + "_wrong", "1234");

        Response loginResponse = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_NOT_FOUND, loginResponse.statusCode());
        assertEquals("Учетная запись не найдена", loginResponse.path("message"));

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");

    }

    @DisplayName("Нельзя авторизоваться с неверным паролем")
    @Description("Проверяем, что при неверном пароле возвращается ошибка авторизации")
    @Test
    public void courierCannotLoginWithWrongPassword() {
        // Проверка:
        // - система возвращает ошибку,
        // - если указан не верный пароль.

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "4321");

        Response response = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_NOT_FOUND,response.statusCode());
        assertEquals("Учетная запись не найдена", response.path("message"));

        courierId = courierClient.login(new Credentials(login, "1234")).path("id");
    }

    @DisplayName("Нельзя авторизоваться несуществующим пользователем")
    @Description("Проверяем, что несуществующий пользватель не может авторизоваться")
    @Test
    public void courierCannotLoginWithNonExistentUser() {
        // Проверка:
        // авторизация под несуществующим пользователем
        // возвращает ошибку.

        CourierClient courierClient = new CourierClient();

        Credentials credentials = new Credentials("nonexisten_" + System.currentTimeMillis(), "1234");

        Response response = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_NOT_FOUND,response.statusCode());
        assertEquals("Учетная запись не найдена", response.path("message"));
    }

    @DisplayName("Успешная авторизация возвращает id")
    @Description("Проверяем, что после успешной авторизации в ответе возвращается id курьера")
    @Test
    public void successfulLoginReturnsId() {
        // Проверка:
        // - успешная авторизация
        // возвращает id курьераю

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();

        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");

        Response response = courierClient.login(credentials);
        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertNotNull(response.path("id"));

        courierId = response.path("id");
    }

    @After
    public void deleteCourier() {
        if (courierId != 0) {
            CourierClient courierClient = new CourierClient();
            courierClient.delete(courierId);
        }
    }
}

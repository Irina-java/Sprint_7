package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import model.Credentials;
import org.junit.After;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.apache.http.HttpStatus;


public class CourierCreateTest {

    private int courierId;

    @DisplayName("Создание курьера")
    @Description("Проверяем что курьера можно создать, запрос возвращает код 201 и ok: true")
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

        assertEquals(HttpStatus.SC_CREATED, response.statusCode());
        assertTrue(response.path("ok"));

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");
    }

    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверяем, что при повторном создании курьера с тем же логином возвращается код 409 и сообщение об ошибке")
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
        assertEquals(HttpStatus.SC_CONFLICT, secondResponse.statusCode());
        assertEquals("Этот логин уже используется", secondResponse.path("message"));
    }

    @DisplayName("Нельзя сздать курьера без логига")
    @Description("Проверяем, что при создании курьера без логина возвращается ошибка")
    @Test
    public  void courierCannotBeCreatedWithoutLogin() {
        // Проверка: если не передать login,
        // запрос возвращает ошибку.
        // Дополнительно проверяется:
        // - код ответа 400.

        Courier courier = new Courier(null, "1234", "Ирина" );
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для создания учетной записи", response.path("message"));
    }

    @DisplayName("Нельзя создать курьера без пароля")
    @Description("Проверяем, что при создании курьера без пароля возвращается ошибка")
    @Test
    public void courierCannotBeCreatedWithoutPassword() {
        // Проверка: если не передать password,
        // запрос возвращает ошибку.
        // Дополнительно проверяется:
        // - код ответа 400.

        Courier courier = new Courier("irina_test_" + System.currentTimeMillis(), null, "Ирина");
        CourierClient courierClient = new CourierClient();

        Response response = courierClient.create(courier);
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для создания учетной записи", response.path("message"));
    }

    @DisplayName("При успешном создании курьера возвращается ok=true")
    @Description("Проверяем, что при успешном создании курьера в ответе возвращается ok=true")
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
        if (courierId !=0) {
            CourierClient courierClient = new CourierClient();
            courierClient.delete(courierId);
        }
    }
}

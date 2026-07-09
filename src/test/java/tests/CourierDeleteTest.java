package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.apache.http.HttpStatus;

import static org.junit.Assert.*;

public class CourierDeleteTest {

    private int courierId;
    private String login;
    private CourierClient courierClient;

    @Before
    public void setUp() {
        login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);
        courierId = loginResponse.path("id");
    }

    @DisplayName("Удаление существующего курьера")
    @Description("Проверяем, что существующего курьера можно удалить")
    @Test
    public void courierCanBeDeleted() {
        // Прооверка:
        // - успешный запрос удаления курьера возвращает ok: true.

        Response deleteResponse = courierClient.delete(courierId);

        assertEquals(HttpStatus.SC_OK, deleteResponse.statusCode());
        assertNotNull(deleteResponse.path("ok"));
    }

    @DisplayName("Нельзя удалить курьера без id")
    @Description("Проверяем, что при удалении курьера без id возвращается ошибка")
    @Test
    public void courierCannotBeDeleteWithoutId() {
        // Проверка:
        // - если не передать id курьера, запрос возвращает ошибку
        // - неуспешный запрос возвращает соответствующую ошибку
        // Примечание:
        // - фактически стенд возвращает статус 404 вместо ожидаемого 400.

        CourierClient courierClient = new CourierClient();

        Response response = courierClient.deleteWithoutId();
        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());
        assertEquals("Недостаточно данных для удаления курьера", response.path("message"));
    }

    @DisplayName("Нельзя удалить не существующего курьера")
    @Description("Проверяем, что при удалении несуществующего курьера возвращается ошибка")
    @Test
    public void courierCannotBeDeleteWithNonexistentId() {
        // Проверка:
        // - если передать несуществующий id курьера, запрос возвращает ошибку.
        // - неуспешный запрос возвращает соответствующую ошибку

        CourierClient courierClient = new CourierClient();

        Response response = courierClient.delete(999999);
        assertEquals(HttpStatus.SC_NOT_FOUND, response.statusCode());
        assertEquals("Курьера с таким id нет", response.path("message"));
    }

}

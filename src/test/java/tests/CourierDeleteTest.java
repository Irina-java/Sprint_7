package tests;

import client.CourierClient;
import io.restassured.response.Response;
import model.Courier;
import model.Credentials;
import org.junit.Test;

import static org.junit.Assert.*;

public class CourierDeleteTest {

    @Test
    public void courierCanBeDeleted() {
        // Прооверка:
        // - успешный запрос удаления курьера возвращает ok: true.

        String login = "irina_test_" + System.currentTimeMillis();

        Courier courier = new Courier(login, "1234", "Ирина");
        CourierClient courierClient = new CourierClient();
        courierClient.create(courier);

        Credentials credentials = new Credentials(login, "1234");
        Response loginResponse = courierClient.login(credentials);

        int courierId = loginResponse.path("id");

        Response deleteResponse = courierClient.delete(courierId);

        assertEquals(200, deleteResponse.statusCode());
        assertNotNull(deleteResponse.path("ok"));
    }

    @Test
    public void courierCannotBeDeleteWithoutId() {
        // Проверка:
        // - если не передать id курьера, запрос возвращает ошибку
        // - неуспешный запрос возвращает соответствующую ошибку
        // Примечание:
        // - фактически стенд возвращает статус 404 вместо ожидаемого 400.

        CourierClient courierClient = new CourierClient();

        Response response = courierClient.deleteWithoutId();
        assertEquals(400, response.statusCode());
    }
    @Test
    public void courierCannotBeDeleteWithNonexistentId() {
        // Проверка:
        // - если передать несуществующий id курьера, запрос возвращает ошибку.
        // - неуспешный запрос возвращает соответствующую ошибку

        CourierClient courierClient = new CourierClient();

        Response response = courierClient.delete(999999);
        assertEquals(404, response.statusCode());
    }

}

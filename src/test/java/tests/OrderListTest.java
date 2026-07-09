package tests;

import client.OrderClient;
import io.restassured.response.Response;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.apache.http.HttpStatus;

public class OrderListTest {

    @DisplayName("Получение списка заказа")
    @Description("Проверяем, что запрос на получение списка заказа возвращает код 200 и список заказов")
    @Test
    public void getOrdersReturnsOrderList() {
        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrders();
        assertEquals(HttpStatus.SC_OK, response.statusCode());
        assertNotNull(response.path("orders"));
    }
}

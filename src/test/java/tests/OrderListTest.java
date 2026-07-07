package tests;

import client.OrderClient;
import io.restassured.response.Response;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class OrderListTest {

    @Test
    public void getOrdersReturnsOrderList() {
        OrderClient orderClient = new OrderClient();

        Response response = orderClient.getOrders();
        assertEquals(200, response.statusCode());
        assertNotNull(response.path("orders"));
    }
}

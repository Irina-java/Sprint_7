package tests;

import client.OrderClient;
import io.restassured.response.Response;
import model.Order;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(Parameterized.class)

public class OrderCreateTest {
    private final String[] color;

    public OrderCreateTest(String[] color) {
        this.color = color;
    }
        @Parameterized.Parameters
                public static Object[][] getColor() {
            return new Object[][]{
                    {new String[]{"BLACK"}},
                    {new String[]{"GREY"}},
                    {new String[]{"BLACK", "GREY"}},
                    {new String[]{}},
            };
        }
            @Test
                    public void orderCanBeCreated() {
                Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", color);
                OrderClient orderClient = new OrderClient();

                Response response = orderClient.create(order);
                assertEquals(201, response.statusCode());
                assertNotNull(response.path("track"));
            }

    }


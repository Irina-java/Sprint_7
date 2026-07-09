package tests;

import client.OrderClient;
import io.restassured.response.Response;
import model.Order;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.apache.http.HttpStatus;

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

        @DisplayName("Создание заказа")
        @Description("Проверяем, что заказуспешно создается для всех вариантов выбора цвета и возвращается track")
            @Test
                    public void orderCanBeCreated() {
                Order order = new Order("Ирина", "Иванова", "ул. Ленина, 1", 4, "89999999999", 5, "2025-07-07", "Комментарий", color);
                OrderClient orderClient = new OrderClient();

                Response response = orderClient.create(order);
                assertEquals(HttpStatus.SC_CREATED, response.statusCode());
                assertNotNull(response.path("track"));
            }

    }


package stellarburgers.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import stellarburgers.config.RestConfig;
import stellarburgers.model.Order;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String ORDERS_PATH = "/api/orders";

    @Step("Создание заказа с авторизацией")
    public Response createOrder(String accessToken, Order order) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderNoAuth(Order order) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .body(order)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Получение заказов с авторизацией")
    public Response getOrders(String accessToken) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS_PATH);
    }

    @Step("Получение заказов без авторизации")
    public Response getOrdersNoAuth() {
        return given()
                .spec(RestConfig.getBaseSpec())
                .when()
                .get(ORDERS_PATH);
    }
}

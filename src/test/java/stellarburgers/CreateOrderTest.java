package stellarburgers;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.client.IngredientsClient;
import stellarburgers.client.OrderClient;
import stellarburgers.client.UserClient;
import stellarburgers.model.Order;
import stellarburgers.model.User;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private IngredientsClient ingredientsClient;
    private User user;
    private String accessToken;
    private List<String> ingredientIds;
    private final Faker faker = new Faker();

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        ingredientsClient = new IngredientsClient();

        user = new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );
        Response registerResponse = userClient.createUser(user);
        accessToken = registerResponse.path("accessToken");

        ingredientIds = ingredientsClient.getIngredients()
                .then()
                .extract()
                .jsonPath()
                .getList("data._id");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Заказ с валидными ингредиентами и авторизацией возвращает 200")
    public void createOrderWithAuthAndIngredientsReturns200() {
        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));

        Response response = orderClient.createOrder(accessToken, order);

        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    @Description("Заказ без токена авторизации но с ингредиентами")
    public void createOrderWithoutAuthReturns200() {
        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));

        Response response = orderClient.createOrderNoAuth(order);

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Заказ без ингредиентов возвращает ошибку 400")
    public void createOrderWithoutIngredientsReturns400() {
        Order order = new Order(new ArrayList<>());

        Response response = orderClient.createOrder(accessToken, order);

        response.then()
                .statusCode(400)
                .body("success", is(false));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Заказ с невалидным хешем ингредиента возвращает 500")
    public void createOrderWithInvalidHashReturns500() {
        Order order = new Order(List.of("invalidhash123"));

        Response response = orderClient.createOrder(accessToken, order);

        response.then()
                .statusCode(500);
    }
}

package stellarburgers;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.client.UserClient;
import stellarburgers.model.User;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class UpdateUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;
    private final Faker faker = new Faker();

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = new User(
                faker.internet().emailAddress(),
                faker.internet().password(6, 10),
                faker.name().firstName()
        );
        Response response = userClient.createUser(user);
        accessToken = response.path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email с авторизацией")
    @Description("Обновление email авторизованного пользователя возвращает 200")
    public void updateEmailWithAuthReturns200() {
        User updatedUser = new User();
        updatedUser.setEmail(faker.internet().emailAddress());

        Response response = userClient.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Изменение имени с авторизацией")
    @Description("Обновление имени авторизованного пользователя возвращает 200")
    public void updateNameWithAuthReturns200() {
        User updatedUser = new User();
        updatedUser.setName(faker.name().firstName());

        Response response = userClient.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Изменение email без авторизации")
    @Description("Обновление email без токена возвращает 401")
    public void updateEmailWithoutAuthReturns401() {
        User updatedUser = new User();
        updatedUser.setEmail(faker.internet().emailAddress());

        Response response = userClient.updateUserNoAuth(updatedUser);

        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение имени без авторизации")
    @Description("Обновление имени без токена возвращает 401")
    public void updateNameWithoutAuthReturns401() {
        User updatedUser = new User();
        updatedUser.setName(faker.name().firstName());

        Response response = userClient.updateUserNoAuth(updatedUser);

        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}

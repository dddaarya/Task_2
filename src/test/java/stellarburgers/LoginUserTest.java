package stellarburgers;

import com.github.javafaker.Faker;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.client.UserClient;
import stellarburgers.model.Credentials;
import stellarburgers.model.User;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class LoginUserTest {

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
    @DisplayName("Логин под существующим пользователем")
    @Description("Вход с корректными данными возвращает 200")
    public void loginWithValidCredentialsReturns200() {
        Response response = userClient.loginUser(Credentials.from(user));

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Вход с неверными данными возвращает 401")
    public void loginWithInvalidCredentialsReturns401() {
        Credentials invalidCredentials = new Credentials("wrong@email.com", "wrongpassword");

        Response response = userClient.loginUser(invalidCredentials);

        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}

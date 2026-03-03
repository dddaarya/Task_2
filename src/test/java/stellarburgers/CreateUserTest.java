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

public class CreateUserTest {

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
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации нового пользователя")
    public void createUniqueUserReturns200() {
        Response response = userClient.createUser(user);
        accessToken = response.path("accessToken");

        response.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    @Description("Повторная регистрация возвращает ошибку 403")
    public void createDuplicateUserReturns403() {
        Response firstResponse = userClient.createUser(user);
        accessToken = firstResponse.path("accessToken");

        Response response = userClient.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля email")
    @Description("Регистрация без email возвращает ошибку 403")
    public void createUserWithoutEmailReturns403() {
        user.setEmail(null);
        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля password")
    @Description("Регистрация без пароля возвращает ошибку 403")
    public void createUserWithoutPasswordReturns403() {
        user.setPassword(null);
        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля name")
    @Description("Регистрация без имени возвращает ошибку 403")
    public void createUserWithoutNameReturns403() {
        user.setName(null);
        Response response = userClient.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}

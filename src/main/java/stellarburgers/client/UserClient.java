package stellarburgers.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import stellarburgers.config.RestConfig;
import stellarburgers.model.Credentials;
import stellarburgers.model.User;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String REGISTER_PATH = "/api/auth/register";
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String USER_PATH = "/api/auth/user";

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .body(user)
                .when()
                .post(REGISTER_PATH);
    }

    @Step("Логин пользователя")
    public Response loginUser(Credentials credentials) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .body(credentials)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Изменение данных пользователя с авторизацией")
    public Response updateUser(String accessToken, User user) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(USER_PATH);
    }

    @Step("Изменение данных пользователя без авторизации")
    public Response updateUserNoAuth(User user) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .body(user)
                .when()
                .patch(USER_PATH);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .spec(RestConfig.getBaseSpec())
                .header("Authorization", accessToken)
                .when()
                .delete(USER_PATH);
    }
}

package stellarburgers.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import stellarburgers.config.RestConfig;

import static io.restassured.RestAssured.given;

public class IngredientsClient {

    private static final String INGREDIENTS_PATH = "/api/ingredients";

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .spec(RestConfig.getBaseSpec())
                .when()
                .get(INGREDIENTS_PATH);
    }
}

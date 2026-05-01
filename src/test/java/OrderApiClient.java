import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.List;
import static io.restassured.RestAssured.given;

public class OrderApiClient {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    static {
        RestAssured.baseURI = BASE_URI;
    }

    @Step("Вызов API POST api/orders создания заказа с токеном авторизации и ингридиентами")
    public Response createOrder(List<String> ingredients, String userToken) {
        OrderModel order= new OrderModel(ingredients);
        return given()
                .header("Authorization", userToken)
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/orders");
    }

    @Step("Вызов API POST api/orders создания заказа без токена авторизации с ингридиентами")
    public Response createOrderWithoutToken(List<String> ingredients) {
        OrderModel order= new OrderModel(ingredients);
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/orders");
    }

    @Step("Вызов API POST api/orders создания заказа без ингридиентов с токеном авторизации")
    public Response createOrderWithoutIngredients(String userToken) {
        OrderModel order= new OrderModel();
        return given()
                .header("Authorization", userToken)
                .header("Content-type", "application/json")
                .body(order)
                .post("/api/orders");
    }
}
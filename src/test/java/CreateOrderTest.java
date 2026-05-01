import io.restassured.response.Response;
import org.junit.*;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;
import java.util.List;
import io.qameta.allure.junit4.DisplayName;

public class CreateOrderTest {
    private final UserApiClient userClient = new UserApiClient();
    private final OrderApiClient orderClient = new OrderApiClient();
    private String userToken;

    private static final String EMAIL = "test_order@mail.com";
    private static final String PASSWORD = "Qwertyuiop_order";
    private static final String NAME = "test0105_order";
    private static final List<String> RIGHT_INGREDIENTS = Arrays.asList(
            "61c0c5a71d1f82001bdaaa6d",
            "61c0c5a71d1f82001bdaaa70"
    );
    private static final List<String> WRONG_INGREDIENTS = Arrays.asList(
            "61c0c5a71d1f82001bdaaa6d1"
    );

    @Before
    public void createUserAndGetToken() {
        UserModel user = new UserModel(EMAIL, PASSWORD, NAME);
        userClient.createUser(user);

        Response loginResponse = userClient.loginUser(EMAIL, PASSWORD);
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));
        userToken = loginResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создать заказ с авторизацией")
    public void createOrderAndCheckResponse() {
        Response createOrderResponse = orderClient.createOrder(RIGHT_INGREDIENTS, userToken);
        createOrderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("order.owner", notNullValue())
                .body("order.owner.name", equalTo(NAME))
                .body("order.owner.email", equalTo(EMAIL));
    }

    @Test
    @DisplayName("Создать заказ без авторизации")
    public void createOrderWithoutTokenAndCheckResponse() {
        Response createOrderResponse = orderClient.createOrderWithoutToken(RIGHT_INGREDIENTS);
        createOrderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("order.owner", nullValue());
    }

    @Test
    @DisplayName("Создать заказ с ингридиентами")
    public void createOrderWithIngredientsAndCheckResponse() {
        Response createOrderResponse = orderClient.createOrder(RIGHT_INGREDIENTS, userToken);
        createOrderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
        List<String> actualIds = createOrderResponse.jsonPath().getList("order.ingredients._id");
        Assert.assertEquals(RIGHT_INGREDIENTS, actualIds);
    }

    @Test
    @DisplayName("Создать заказ без ингридиентов")
    public void createOrderWithoutIngredientsReturnsError() {
        Response createOrderResponse = orderClient.createOrderWithoutIngredients(userToken);
        createOrderResponse.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", containsString("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создать заказ с неверным хешем ингридиентов")
    public void createOrderWithWrongIngredientsIdsHashReturnsServerError() {
        Response createOrderResponse = orderClient.createOrder(WRONG_INGREDIENTS, userToken);
        createOrderResponse.then()
                .statusCode(500);
    }

    @After
    public void deleteUserAfterTest() {
        if (userToken != null && !userToken.isEmpty()) {
            userClient.deleteUser(userToken);
        }
    }
}
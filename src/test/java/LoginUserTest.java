import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.*;
import static org.hamcrest.Matchers.*;

public class LoginUserTest {
    private final UserApiClient client = new UserApiClient();
    private String userToken;
    private static final String EMAIL = "test_login@mail.com";
    private static final String PASSWORD = "Qwertyuiop_login";
    private static final String NAME = "test0105_login";

    @Before
    public void createUserForLogin() {
        UserModel user = new UserModel(EMAIL, PASSWORD, NAME);
        client.createUser(user);
    }

    @Test
    @DisplayName("Логин существующего пользователя")
    public void loginCreatedUserAndCheckResponse() {
        Response loginResponse = client.loginUser(EMAIL, PASSWORD);
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Логин пользователя с неверной почтой")
    public void loginWithWrongEmailReturnsError() {
        Response loginResponse = client.loginUser("yxyxy111", PASSWORD);
        loginResponse.then()
                .statusCode(401)
                .body("message", containsString("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин пользователя с неверным паролем")
    public void loginWithWrongPasswordReturnsError() {
        Response loginResponse = client.loginUser(EMAIL, "popopo222");
        loginResponse.then()
                .statusCode(401)
                .body("message", containsString("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин пользователя с неверными почтой и паролем")
    public void loginWithWrongEmailAndPasswordReturnsError() {
        Response loginResponse = client.loginUser("yxyxy111", "popopo222");
        loginResponse.then()
                .statusCode(401)
                .body("message", containsString("email or password are incorrect"));
    }

    @After
    public void loginAndDeleteUserAfterTest() {
        Response loginResponse = client.loginUser(EMAIL, PASSWORD);
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));
        userToken = loginResponse.jsonPath().getString("accessToken");
        if (userToken != null && !userToken.isEmpty()) {
            client.deleteUser(userToken);
        }
    }
}
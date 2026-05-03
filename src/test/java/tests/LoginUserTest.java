package tests;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.UserDataGenerate;
import model.UserModel;
import steps.UserApiClient;
import org.junit.*;
import static org.hamcrest.Matchers.*;

public class LoginUserTest {
    private final UserApiClient client = new UserApiClient();
    private String userToken;
    private String EMAIL;
    private String PASSWORD;

    @Before
    public void createUserForLogin() {
        UserModel user = UserDataGenerate.generateUser();
        client.createUser(user);
        this.EMAIL = user.getEmail();
        this.PASSWORD = user.getPassword();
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
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.*;
import static org.hamcrest.Matchers.*;

public class CreateUserTest {
    private final UserApiClient client = new UserApiClient();
    private String userToken;
    private static final String EMAIL = "test_create_0105@mail.com";
    private static final String PASSWORD = "Qwertyuiop_create";
    private static final String NAME = "test0105_create";

    @Before
    public void createUserForLogin() {
        UserModel user = new UserModel(EMAIL, PASSWORD, NAME);
        Response createResponse = client.createUser(user);
        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создать уникального пользователя")
    public void createUniquesUserAndCheckResponse() {
    }

    @Test
    @DisplayName("Создать пользователя, который уже зарегистрирован")
    public void createDuplicatedUserReturnsError() {
        UserModel user = new UserModel(EMAIL, PASSWORD, NAME);
        client.createUser(user);
        Response dublicateResponse = client.createUser(user);
        dublicateResponse.then()
                .statusCode(403)
                .body("message", containsString("User already exists"));
    }

    @Test
    @DisplayName("Создать пользователя без почты")
    public void createNewUserWithoutEmailReturnsError() {
        Response withoutLoginResponse = client.createUserWithoutEmail(PASSWORD, NAME);
        withoutLoginResponse.then()
                .statusCode(403)
                .body("message", containsString("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создать пользователя без пароля")
    public void createNewUserWithoutPasswordReturnsError() {
        Response withoutPasswordResponse = client.createUserWithoutPassword(EMAIL,NAME);
        withoutPasswordResponse.then()
                .statusCode(403)
                .body("message", containsString("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создать пользователя без имени")
    public void createNewUserWithoutNameReturnsError() {
        Response withoutPasswordResponse = client.createUserWithoutName(EMAIL,PASSWORD);
        withoutPasswordResponse.then()
                .statusCode(403)
                .body("message", containsString("Email, password and name are required fields"));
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
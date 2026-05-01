import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;

public class UserApiClient {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    static {
        RestAssured.baseURI = BASE_URI;
    }

    @Step("Вызов API POST api/auth/register для создания пользователя")
    public Response createUser(UserModel user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .post("/api/auth/register");
    }

    @Step("Вызов API POST api/auth/register для создания пользователя без почты")
    public Response createUserWithoutEmail(String password, String name) {
        UserModel user= new UserModel();
        user.setPassword(password);
        user.setName(name);
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .post("/api/auth/register");
    }

    @Step("Вызов API POST api/auth/register для создания пользователя без пароля")
    public Response createUserWithoutPassword(String email, String name) {
        UserModel user = new UserModel();
        user.setEmail(email);
        user.setName(name);
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .post("/api/auth/register");
    }

    @Step("Вызов API POST api/auth/register для создания пользователя без имени")
    public Response createUserWithoutName(String email, String password) {
        UserModel user = new UserModel();
        user.setEmail(email);
        user.setName(password);
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .post("/api/auth/register");
    }

    @Step("Вызов API POST api/auth/login для входа пользователя в систему")
    public Response loginUser(String email, String password) {
        UserModel loginBody = new UserModel();
        loginBody.setEmail(email);
        loginBody.setPassword(password);
        return given()
                .header("Content-type", "application/json")
                .body(loginBody)
                .post("/api/auth/login");
    }

    @Step("Вызов API DELETE api/auth/user для удаления пользователя")
    public void deleteUser(String userToken) {
        given()
                .header("Authorization", userToken)
                .delete("/api/auth/user");
    }
}
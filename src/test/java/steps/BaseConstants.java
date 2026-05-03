package steps;

import io.restassured.RestAssured;

public class BaseConstants {
    public static final String BASE_URI = "https://stellarburgers.education-services.ru";
    public static final String REGISTER = "/api/auth/register";
    public static final String LOGIN = "/api/auth/login";
    public static final String DELETE = "/api/auth/user";
    public static final String ORDER = "/api/orders";

    static {
        RestAssured.baseURI = BASE_URI;
    }
}
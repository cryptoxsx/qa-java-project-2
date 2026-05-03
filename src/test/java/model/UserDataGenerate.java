package model;
import org.apache.commons.lang3.RandomStringUtils;

public class UserDataGenerate {
    public static UserModel generateUser() {
        return new UserModel (generateEmail(), generateRightPassword(), generateName());
    }
    public static String generateName() {
        return RandomStringUtils.randomAlphabetic(10);
    }
    public static String generateEmail() {
        return String.format("%s@%s.com",
                RandomStringUtils.randomAlphabetic(10),
                RandomStringUtils.randomAlphabetic(5));
    }
    public static String generateRightPassword() {
        return RandomStringUtils.randomAlphanumeric(10);
    }
}

package qa.mobile.config;

/**
 * The platform the tests run on. Chosen once per run: {@code mvn test -Dplatform=ios}.
 * Screens use it to pick the right locator; tests never check it.
 */
public enum Platform {
    ANDROID,
    IOS;

    public static Platform from(String value) {
        return switch (value.trim().toLowerCase()) {
            case "android" -> ANDROID;
            case "ios" -> IOS;
            default -> throw new IllegalArgumentException("Unknown platform '" + value + "', use android or ios");
        };
    }
}

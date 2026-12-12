
package config;

public final class ApiConfig {

    private static final String DEFAULT_BASE_URL =
            "https://restful-booker.herokuapp.com";

    private ApiConfig() {
        // Prevent instantiation
    }

    public static String getBaseUrl() {
        return System.getProperty(
                "baseUrl", DEFAULT_BASE_URL);
    }

    public static String getUsername() {
        return System.getProperty(
                "api.username",
                System.getenv().getOrDefault(
                        "API_USERNAME", "admin"));
    }

    public static String getPassword() {
        return System.getProperty(
                "api.password",
                System.getenv().getOrDefault(
                        "API_PASSWORD", "password123"));
    }
}

package config;

import filters.ApiDiagnosticsFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.LogConfig;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecFactory {

    private RequestSpecFactory() {
    }

    public static RequestSpecification createRequestSpec() {

        return new RequestSpecBuilder()
                .setBaseUri(ApiConfig.getBaseUrl())
                .setContentType("application/json")
                .setAccept("application/json")
                .addFilter(new ApiDiagnosticsFilter())
                .setConfig(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig
                                .httpClientConfig()
                                .setParam(
                                        "http.connection.timeout",
                                        10000)
                                .setParam(
                                        "http.socket.timeout",
                                        15000))
                        .logConfig(LogConfig.logConfig()
                                .blacklistHeader("Authorization")
                                .blacklistHeader("Cookie")
                                .blacklistHeader("Set-Cookie")
                                .blacklistHeader("X-API-Key")))
                .build();
    }
}

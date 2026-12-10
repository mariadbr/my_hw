package api.specs;

import api.configs.Config;
import api.models.LoginUserRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import com.github.viclovsky.swagger.coverage.FileSystemOutputWriter;
import com.github.viclovsky.swagger.coverage.SwaggerCoverageRestAssured;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.github.viclovsky.swagger.coverage.SwaggerCoverageConstants.OUTPUT_DIRECTORY;

public class RequestSpecs {
    private static final Map<String, String> authHeaders =
            new ConcurrentHashMap<>(Map.of("admin", "Basic YWRtaW46YWRtaW4="));

    private RequestSpecs() {}

    private static RequestSpecBuilder defaultRequestBuilder() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
//                .setConfig(
//                        RestAssuredConfig.config()
//                                .logConfig(LogConfig.logConfig()
//                                        .enableLoggingOfRequestAndResponseIfValidationFails()
//                                        .blacklistHeader("Authorization")))
                .addFilters(List.of(new RequestLoggingFilter(), new ResponseLoggingFilter(),
                        //автоматически все запросы будут логироваться в allure
                        new AllureRestAssured(), new SwaggerCoverageRestAssured(
                                //теперь будет складываться в target/swagger-coverage-output
                                new FileSystemOutputWriter(
                                        Paths.get("target/" + OUTPUT_DIRECTORY)))))
                .setBaseUri(Config.getProperty("server"));
    }

    public static RequestSpecification unauthSpec() {
        return defaultRequestBuilder().build();
    }

    public static RequestSpecification adminSpec() {
        return defaultRequestBuilder().addHeader("authorization", authHeaders.get("admin")).build();
    }

    public static String getAuthHeader(String username, String password) {
        String userAuthHeader;

        if (!authHeaders.containsKey(username)) {
            userAuthHeader =
                    new CrudRequester(
                                    RequestSpecs.unauthSpec(),
                                    Endpoint.AUTH_LOGIN,
                                    ResponseSpecs.requestReturnsOK())
                            .post(
                                    LoginUserRequest.builder()
                                            .username(username)
                                            .password(password)
                                            .build())
                            .extract()
                            .header("authorization");

            authHeaders.put(username, userAuthHeader);
        } else {
            userAuthHeader = authHeaders.get(username);
        }

        return userAuthHeader;
    }

    public static void forgetUser(String username) {
        authHeaders.remove(username);
    }

    public static RequestSpecification authAsUser(String username, String password) {

        return defaultRequestBuilder()
                .addHeader("authorization", getAuthHeader(username, password))
                .build();
    }
}

package iteration2.api;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.http.Fault;

import common.annotations.FraudCheckMock;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Locale;

public class FraudCheckWireMockExtension implements BeforeEachCallback, AfterEachCallback {
    private WireMockServer wireMockServer;
    private String endpoint;

    @Override
    public void beforeEach(ExtensionContext context) {
        // Find the FraudCheckMock annotation on the test method or class
        FraudCheckMock mockConfig =
                context.getTestMethod()
                        .map(method -> method.getAnnotation(FraudCheckMock.class))
                        .orElseGet(
                                () ->
                                        context.getTestClass()
                                                .map(
                                                        clazz ->
                                                                clazz.getAnnotation(
                                                                        FraudCheckMock.class))
                                                .orElse(null));

        if (mockConfig != null) {
            setupWireMock(mockConfig);
        }
    }

    private void setupWireMock(FraudCheckMock annotation) {
        wireMockServer =
                new WireMockServer(WireMockConfiguration.wireMockConfig().port(annotation.port()));
        wireMockServer.start();
        endpoint = annotation.endpoint();
        WireMock.configureFor("0.0.0.0", annotation.port());

        // Create the response body based on annotation parameters
        String responseBody =
                String.format(
                        Locale.ROOT,
                        "{\n"
                                + "  \"status\": \"%s\",\n"
                                + "  \"decision\": \"%s\",\n"
                                + "  \"riskScore\": %.1f,\n"
                                + "  \"reason\": \"%s\",\n"
                                + "  \"requiresManualReview\": %s,\n"
                                + "  \"additionalVerificationRequired\": %s\n"
                                + "}",
                        annotation.status(),
                        annotation.decision(),
                        annotation.riskScore(),
                        annotation.reason(),
                        annotation.requiresManualReview(),
                        annotation.additionalVerificationRequired());

        var response =
                aResponse()
                        .withStatus(annotation.httpStatus())
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody);

        // добавляется задержка
        if (annotation.delayMs() > 0) {
            response.withFixedDelay(annotation.delayMs());
        }
        // добавляется сетевой сбой
        if (annotation.serviceFault() == FraudCheckMock.ServiceFault.CONNECTION_RESET) {
            response.withFault(Fault.CONNECTION_RESET_BY_PEER);
        }

        // Mock the fraud detection service endpoint
        stubFor(post(urlPathMatching(annotation.endpoint())).willReturn(response));
    }

    @Override
    public void afterEach(ExtensionContext context) {
        if (wireMockServer != null) {
            try {
                if (context.getExecutionException().isEmpty()) {
                    wireMockServer.verify(postRequestedFor(urlPathMatching(endpoint)));
                }
            } finally {
                wireMockServer.stop();
            }
        }
    }

    public String getBaseUrl() {
        if (wireMockServer != null) {
            return "http://host.docker.internal:" + wireMockServer.port();
        }
        return null;
    }
}

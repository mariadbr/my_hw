package iteration2.ui;

import api.configs.Config;
import api.models.CreateUserRequest;
import api.specs.RequestSpecs;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;

import com.codeborne.selenide.logevents.SelenideLogger;
import common.extensions.DepositExtension;
import common.helpers.StepLogger;

import io.qameta.allure.selenide.AllureSelenide;
import iteration2.api.BaseTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;

@ExtendWith(DepositExtension.class)
public class BaseUiTest extends BaseTest {
    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("uiRemote");
        Configuration.baseUrl = Config.getProperty("uiBaseUrl");
        Configuration.browser = Config.getProperty("browser");
        Configuration.browserSize = Config.getProperty("browserSize");
        Configuration.headless = true;
        Configuration.timeout = 10000;
        //настроена автоматическая интеграция Allure и Selenide
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());

        Configuration.browserCapabilities.setCapability(
                "selenoid:options", Map.of("enableVNC", true, "enableLog", true));
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }

    public static void authAsUser(String username, String password) {
        StepLogger.log("Авторизация пользователя " + username + " в браузере через API", () -> {
            String userAuthHeader = RequestSpecs.getAuthHeader(username, password);
            Selenide.open("/");
            Selenide.localStorage().setItem("authToken", userAuthHeader);
        });
    }

    public static void authAsUser(CreateUserRequest createUserRequest) {
        authAsUser(createUserRequest.getUsername(), createUserRequest.getPassword());
    }
}

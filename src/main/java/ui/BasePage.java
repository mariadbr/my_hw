package ui;

import static com.codeborne.selenide.Selenide.$;

import static org.assertj.core.api.Assertions.assertThat;

import api.models.CreateUserRequest;
import api.specs.RequestSpecs;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;

import common.helpers.StepLogger;

import io.qameta.allure.Allure;

import lombok.Getter;

import org.openqa.selenium.Alert;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@Getter
public abstract class BasePage<T extends BasePage> {
    protected SelenideElement accountSelector = $("select.account-selector");
    protected SelenideElement userName = $("span.user-name");

    abstract String url();

    public T open() {
        return StepLogger.log("Открыть страницу " + url(), () -> {
            T page = Selenide.open(url(), (Class<T>) this.getClass());
            attachScreenshot();
            return page;
        });
    }

    public T checkAlertMessageAndAccept(String... expectedMessages) {
        //        Alert alert = RetryUtils.retry(
        //                () -> {
        //                    try {
        //                        return switchTo().alert();
        //                    } catch (org.openqa.selenium.NoAlertPresentException e) {
        //                        return null;
        //                    }
        //                },
        //                result -> result != null,
        //                5,
        //                1000
        //        );
        return StepLogger.log(
                "Проверить и закрыть уведомление: " + String.join(", ", expectedMessages), () -> {
                    Alert alert =
                            new WebDriverWait(
                                            WebDriverRunner.getWebDriver(), Duration.ofSeconds(10))
                                    .until(ExpectedConditions.alertIsPresent());

                    try {
                        assertThat(alert.getText()).contains(expectedMessages);
                    } finally {
                        alert.accept();
                        attachScreenshot();
                    }
                    return (T) this;
                });
    }

    public <P extends BasePage> P getPage(Class<P> pageClass) {
        return Selenide.page(pageClass);
    }

    public static void authAsUser(String username, String password) {
        StepLogger.log("Авторизация пользователя " + username + " в браузере через API", () -> {
            String userAuthHeader = RequestSpecs.getAuthHeader(username, password);
            Selenide.open("/");
            Selenide.localStorage().setItem("authToken", userAuthHeader);
            attachScreenshot();
        });
    }

    public static void authAsUser(CreateUserRequest createUserRequest) {
        authAsUser(createUserRequest.getUsername(), createUserRequest.getPassword());
    }

    public T refreshPage() {
        return StepLogger.log("Обновить страницу " + url(), () -> {
            Selenide.refresh();
            attachScreenshot();
            return (T) this;
        });
    }

    public T checkUserName(String expectedName) {
        return StepLogger.log("Проверить имя пользователя: " + expectedName, () -> {
            userName.shouldBe(Condition.visible).shouldHave(Condition.exactText(expectedName));
            attachScreenshot();
            return (T) this;
        });
    }

    protected static void attachScreenshot() {
        byte[] screenshot = Selenide.screenshot(OutputType.BYTES);

        if (screenshot != null) {
            Allure.getLifecycle().addAttachment(
                    "Скриншот страницы", "image/png", "png", screenshot);
        }
    }
}

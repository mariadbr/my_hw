package ui;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import common.helpers.StepLogger;

import lombok.Getter;

@Getter
public class UserDashboard extends BasePage<UserDashboard> {
    public static final String USER_DEFAULT_NAME = "Noname";

    private SelenideElement depositMoneyButton = $(Selectors.byText("💰 Deposit Money"));
    private SelenideElement makeTransferButton = $(Selectors.byText("🔄 Make a Transfer"));
    private SelenideElement userInfo = $("div.user-info");

    @Override
    String url() {
        return "/dashboard";
    }

    public UserDashboard openDepositPage() {
        return StepLogger.log("Открыть страницу пополнения счёта", () -> {
            depositMoneyButton.click();
            Selenide.page(UserDepositPage.class).accountSelector.shouldBe(Condition.visible);
            attachScreenshot();
            return this;
        });
    }

    public UserDashboard openTransferPage() {
        return StepLogger.log("Открыть страницу перевода денег", () -> {
            makeTransferButton.click();
            Selenide.page(UserTransferPage.class).accountSelector.shouldBe(Condition.visible);
            attachScreenshot();
            return this;
        });
    }

    public UserDashboard openEditProfilePage() {
        return StepLogger.log("Открыть страницу редактирования профиля", () -> {
            userInfo.click();
            Selenide.page(EditProfilePage.class)
                    .getEnterNewNameInput().shouldBe(Condition.visible);
            attachScreenshot();
            return this;
        });
    }
}

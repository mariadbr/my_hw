package ui;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;

import common.helpers.StepLogger;

import java.time.Duration;

public class UserDepositPage extends BasePage<UserDepositPage> {
    private SelenideElement enterAmountInput =
            $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement depositButton = $(Selectors.byText("💵 Deposit"));

    public UserDepositPage depositMoney(String accountNumber, String amount) {
        StepLogger.log("Заполнить пополнение счёта " + accountNumber + " на " + amount, () -> {
            accountSelector
                    .$$("option")
                    .findBy(Condition.text(accountNumber))
                    .shouldBe(Condition.exist, Duration.ofSeconds(6));

            accountSelector.selectOptionContainingText(accountNumber);
            enterAmountInput.setValue(amount);
            attachScreenshot();
        });
        return StepLogger.log("Отправить форму пополнения счёта", () -> {
            // Снимок до нажатия: действие открывает системный alert.
            attachScreenshot();
            depositButton.click();
            return this;
        });
    }

    @Override
    String url() {
        return "/deposit";
    }
}

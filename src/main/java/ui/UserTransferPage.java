package ui;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;

import common.helpers.StepLogger;

import java.time.Duration;

public class UserTransferPage extends BasePage<UserTransferPage> {
    private SelenideElement enterRecipientAccountInput =
            $(Selectors.byPlaceholder("Enter recipient account number"));
    private SelenideElement enterAmountInput =
            $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement confirmCheckbox = $("#confirmCheck");
    private SelenideElement sendTransferButton = $(Selectors.byText("🚀 Send Transfer"));

    @Override
    String url() {
        return "/transfer";
    }

    public UserTransferPage makeTransfer(
            String senderAccount, String recipientAccount, String amount) {
        String title = "Заполнить перевод " + amount + " со счёта " + senderAccount
                + " на счёт " + recipientAccount;
        StepLogger.log(title, () -> {
            accountSelector
                    .$$("option")
                    .findBy(Condition.text(senderAccount))
                    .shouldBe(Condition.exist, Duration.ofSeconds(6));

            accountSelector.selectOptionContainingText(senderAccount);
            enterRecipientAccountInput.setValue(recipientAccount);
            enterAmountInput.setValue(amount);
            confirmCheckbox.setSelected(true);
            attachScreenshot();
        });
        return StepLogger.log("Отправить форму перевода денег", () -> {
            // Снимок до нажатия: действие открывает системный alert.
            attachScreenshot();
            sendTransferButton.click();
            return this;
        });
    }
}

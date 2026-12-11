package ui;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;

import common.helpers.StepLogger;

import lombok.Getter;

@Getter
public class EditProfilePage extends BasePage<EditProfilePage> {
    private SelenideElement enterNewNameInput = $(Selectors.byPlaceholder("Enter new name"));
    private SelenideElement saveChangesButton = $(Selectors.byText("💾 Save Changes"));

    @Override
    String url() {
        return "/edit-profile";
    }

    public EditProfilePage enterNameAndWaitUntilStable(String name) {
        return StepLogger.log("Ввести имя пользователя: " + name, () -> {
            String currentName = userName.shouldBe(Condition.visible).getText();
            String expectedValue =
                    UserDashboard.USER_DEFAULT_NAME.equals(currentName) ? "" : currentName;

            // Wait for the profile GET to populate the controlled React input.
            enterNewNameInput.shouldHave(Condition.value(expectedValue));
            enterNewNameInput.setValue(name).shouldHave(Condition.value(name));
            attachScreenshot();

            return this;
        });
    }

    public EditProfilePage saveChanges() {
        return StepLogger.log("Сохранить изменения профиля", () -> {
            // Снимок до нажатия: действие открывает системный alert.
            attachScreenshot();
            saveChangesButton.click();
            return this;
        });
    }
}

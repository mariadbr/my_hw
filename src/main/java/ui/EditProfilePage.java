package ui;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;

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
        String currentName = userName.shouldBe(Condition.visible).getText();
        String expectedValue =
                UserDashboard.USER_DEFAULT_NAME.equals(currentName) ? "" : currentName;

        // Wait for the profile GET to populate the controlled React input.
        enterNewNameInput.shouldHave(Condition.value(expectedValue));
        enterNewNameInput.setValue(name).shouldHave(Condition.value(name));

        return this;
    }

    public EditProfilePage saveChanges() {
        saveChangesButton.click();
        return this;
    }
}

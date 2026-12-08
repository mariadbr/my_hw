package iteration2.ui;

import api.generators.RandomData;
import api.models.GetCustomerProfileResponse;
import api.models.UpdateCustomerProfileRequest;

import com.codeborne.selenide.Condition;

import common.annotations.TestVersion;
import common.annotations.UserSession;
import common.storage.SessionStorage;

import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.Test;

import ui.BankAlert;
import ui.EditProfilePage;
import ui.UserDashboard;

public class UpdateNameTest extends BaseUiTest {
    private static final String INITIAL_NAME = "Initial Name";

    @Test
    @UserSession(auth = 1)
    @TestVersion({"preprod_version"})
    public void userCanUpdateName() {
        SessionStorage.getSessionData()
                .getSteps()
                .updateProfile(new UpdateCustomerProfileRequest(INITIAL_NAME));
        String newName = RandomData.getRandomValidName();

        new UserDashboard()
                .open()
                .openEditProfilePage()
                .getPage(EditProfilePage.class)
                .enterNameAndWaitUntilStable(newName)
                .saveChanges()
                .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED_SUCCESSFULLY.getMessage())
                .refreshPage()
                .getUserName()
                .shouldBe(Condition.visible)
                .shouldHave(Condition.exactText(newName));

        // проверка апи
        GetCustomerProfileResponse response =
                SessionStorage.getSessionData().getSteps().getProfile();

        softly.assertThat(newName).isEqualTo(response.getName());
    }

    @Test
    @UserSession(auth = 1)
    @TestVersion({"preprod_version"})
    public void userCannotUpdateNameWithInvalidValue() {
        SessionStorage.getSessionData()
                .getSteps()
                .updateProfile(new UpdateCustomerProfileRequest(INITIAL_NAME));

        new UserDashboard()
                .open()
                .openEditProfilePage()
                .getPage(EditProfilePage.class)
                .enterNameAndWaitUntilStable(RandomStringUtils.randomAlphabetic(2))
                .saveChanges()
                .checkAlertMessageAndAccept(
                        BankAlert.NAME_MUST_CONTAIN_TWO_WORDS_WITH_LETTERS_ONLY.getMessage())
                .refreshPage()
                .getUserName()
                .shouldBe(Condition.visible)
                .shouldBe(Condition.exactText(INITIAL_NAME));

        // проверка апи
        GetCustomerProfileResponse response =
                SessionStorage.getSessionData().getSteps().getProfile();

        softly.assertThat(response.getName()).isEqualTo(INITIAL_NAME);
    }
}

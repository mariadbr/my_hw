package iteration2.api;

import static org.junit.jupiter.api.Assertions.assertNull;

import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.*;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import common.annotations.TestVersion;
import common.helpers.StepLogger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class UpdateNameTest extends BaseTest {
    @Test
    @TestVersion({"preprod_version"})
    public void userCanUpdateNameInProfile() {
        CreateUserRequest createUserRequest =
                RandomModelGenerator.generate(CreateUserRequest.class);

        // создание пользователя
        CreateUserResponse createUserResponse =
                AdminSteps.createUserReturnResponse(createUserRequest);

        String updatedName = RandomData.getRandomValidName();

        UpdateCustomerProfileRequest updateCustomerProfileRequest =
                RandomModelGenerator.generate(UpdateCustomerProfileRequest.class);
        updateCustomerProfileRequest.setName(updatedName);

        // изменение имени
        GetCustomerProfileResponse updateCustomerProfileResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .updateProfile(updateCustomerProfileRequest);

        softly.assertThat(updateCustomerProfileResponse.getId())
                .isEqualTo(createUserResponse.getId());
        softly.assertThat(updateCustomerProfileResponse.getUsername())
                .isEqualTo(createUserResponse.getUsername());
        softly.assertThat(updateCustomerProfileResponse.getName())
                .isEqualTo(updateCustomerProfileRequest.getName());
        softly.assertThat(updateCustomerProfileResponse.getRole().toString())
                .isEqualTo(createUserRequest.getRole());

        // проверка имени
        GetCustomerProfileResponse getCustomerProfileResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getProfile();

        softly.assertThat(getCustomerProfileResponse.getId()).isEqualTo(createUserResponse.getId());
        softly.assertThat(getCustomerProfileResponse.getUsername())
                .isEqualTo(createUserRequest.getUsername());
        softly.assertThat(getCustomerProfileResponse.getName()).isEqualTo(updatedName);
        softly.assertThat(getCustomerProfileResponse.getRole().toString())
                .isEqualTo(createUserRequest.getRole());

        // проверка через бд
        UserDao userDao = DataBaseSteps.getUserByUsername(createUserRequest.getUsername());

        DaoAndModelAssertions.assertThat(updateCustomerProfileRequest, userDao).match();
    }

    @ValueSource(
            strings =
            // negative cases
            {"Stas", "StasMar", "StasMar ", "12 13", "St@s Sta$", ""})
    @ParameterizedTest
    @TestVersion({"preprod_version"})
    public void userCannotUpdateNameToInvalidName(String name) {
        CreateUserRequest createUserRequest =
                RandomModelGenerator.generate(CreateUserRequest.class);

        // создание пользователя
        CreateUserResponse createUserResponse =
                AdminSteps.createUserReturnResponse(createUserRequest);

        UpdateCustomerProfileRequest updateCustomerProfileRequest =
                RandomModelGenerator.generate(UpdateCustomerProfileRequest.class);
        updateCustomerProfileRequest.setName(name);

        // изменение имени
        StepLogger.log("Недопустимое имя '" + name + "' отклоняется с HTTP 400", () -> {
            new CrudRequester(
                            RequestSpecs.authAsUser(
                                    createUserRequest.getUsername(),
                                    createUserRequest.getPassword()),
                            Endpoint.UPDATE_CUSTOMER_PROFILE,
                            ResponseSpecs.requestReturnsBadRequestWithMessage(
                                    AlertMessage.NAME_MUST_CONTAIN_TWO_WORDS.getMessage()))
                    .put(updateCustomerProfileRequest);
        });

        // проверка имени
        GetCustomerProfileResponse getCustomerProfileResponse =
                new UserSteps(createUserRequest.getUsername(), createUserRequest.getPassword())
                        .getProfile();

        softly.assertThat(getCustomerProfileResponse.getId()).isEqualTo(createUserResponse.getId());
        softly.assertThat(getCustomerProfileResponse.getUsername())
                .isEqualTo(createUserRequest.getUsername());
        softly.assertThat(getCustomerProfileResponse.getName()).isNull();
        softly.assertThat(getCustomerProfileResponse.getRole().toString())
                .isEqualTo(UserRole.USER.toString());

        // проверка через бд
        UserDao userDao = DataBaseSteps.getUserByUsername(createUserRequest.getUsername());

        assertNull(userDao.getName());
    }
}

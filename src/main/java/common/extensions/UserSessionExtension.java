package common.extensions;

import api.models.CreateUserRequest;
import api.requests.steps.AdminSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.BasePage;

import java.util.ArrayList;
import java.util.List;

public class UserSessionExtension implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        UserSession annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);

        if (annotation != null) {
            int userCount = annotation.value();
            int authUser = annotation.auth();

            if (userCount < 0) {
                throw new IllegalArgumentException("@UserSession value must not be negative");
            }
            if (authUser < 0 || authUser > userCount) {
                throw new IllegalArgumentException(
                        "@UserSession auth must be 0 (disabled) or a user number from 1 to " + userCount
                );
            }

            List<CreateUserRequest> users = new ArrayList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequest user = AdminSteps.createUserReturnRequest();

                users.add(user);
            }

            SessionStorage.addUsers(users);

            if (authUser > 0) {
                CreateUserRequest user = SessionStorage.getUser(authUser);

                BasePage.authAsUser(user);
            }
        }
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        try {
            SessionStorage.getAllUsersIds().forEach(AdminSteps::deleteById);
        } finally {
            SessionStorage.clear();
        }
    }
}

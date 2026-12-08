package common.extensions;

import api.models.CreateUserRequest;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;

import common.annotations.UserSession;
import common.storage.SessionStorage;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import ui.BasePage;

public class UserSessionExtension implements BeforeEachCallback, AfterEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        UserSession annotation =
                extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);

        if (annotation != null) {
            int userCount = annotation.value();
            int authUser = annotation.auth();

            if (userCount < 0) {
                throw new IllegalArgumentException("@UserSession value must not be negative");
            }
            if (authUser < 0 || authUser > userCount) {
                throw new IllegalArgumentException(
                        "@UserSession auth must be 0 (disabled) or a user number from 1 to "
                                + userCount);
            }

            for (int i = 0; i < userCount; i++) {
                AdminSteps.createUserReturnRequest();
            }

            if (authUser > 0) {
                CreateUserRequest user = SessionStorage.getUser(authUser);

                BasePage.authAsUser(user);
            }
        }
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        try {
            RuntimeException cleanupFailure = null;

            for (int i = 1; i <= SessionStorage.getSessionCount(); i++) {

                try {
                    AdminSteps.deleteById(SessionStorage.getSessionData(i).getId());
                } catch (RuntimeException | AssertionError failure) {

                    if (cleanupFailure == null) {
                        cleanupFailure = new RuntimeException("Failed to delete test users");
                    }

                    cleanupFailure.addSuppressed(failure);
                } finally {
                    RequestSpecs.forgetUser(SessionStorage.getUser(i).getUsername());
                }
            }

            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        } finally {
            SessionStorage.clear();
        }
    }
}

package iteration2.api;

import common.extensions.*;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TimingExtension.class)
@ExtendWith(TestVersionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(WithAccountExtension.class)
public class BaseTest {
    protected SoftAssertions softly;
    protected static final float MARGIN_OF_ERROR = 0.01f;

    @BeforeEach
    public void setupTest() {
        this.softly = new SoftAssertions();
    }

    @AfterEach
    public void afterTest() {
        if (softly != null) {
            softly.assertAll();
        }
    }

    //    @AfterAll
    //    public static void cleanAll() {
    //        List<GetAllUsersResponse> users = AdminSteps.getAllUsers();
    //
    //        for (GetAllUsersResponse user : users) {
    //            AdminSteps.deleteById(user.getId());
    //        }
    //    }

    public static void repeat(int times, Runnable action) {
        for (int i = 0; i < times; i++) {
            action.run();
        }
    }
}

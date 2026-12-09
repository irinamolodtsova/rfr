package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.utils.RandomDataUtils.randomPassword;
import static io.student.rangiffler.utils.RandomDataUtils.randomUsername;

@UsePlaywright
final class LoginNegativeTest {

    @Test
    void rejectsWrongPassword(@User TestUser user, Page page) {
        new LandingPage(page)
                .open()
                .login()
                .setUsername(user.username())
                .setPassword(randomPassword())
                .submit()
                .checkThatErrorIsShown();
    }

    @Test
    void rejectsUnknownUser(Page page) {
        new LandingPage(page)
                .open()
                .login()
                .setUsername(randomUsername())
                .setPassword(randomPassword())
                .submit()
                .checkThatErrorIsShown();
    }
}

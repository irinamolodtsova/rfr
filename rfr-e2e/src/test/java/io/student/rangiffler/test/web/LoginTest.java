package io.student.rangiffler.test.web;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.LoginPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("deep")
@UsePlaywright
final class LoginTest {

  @Test
  void letsExistingUserSignIn(@User TestUser user, Page page) {
    LoginPage login = new LandingPage(page)
        .open()
        .login();
    login.signIn(user.username(), user.password())
        .checkThatMainElementsVisible()
        .header()
        .goToProfile()
        .checkThatUsernameIs(user.username());
  }
}

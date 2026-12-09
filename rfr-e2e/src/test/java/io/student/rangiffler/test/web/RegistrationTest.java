package io.student.rangiffler.test.web;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.UserFixture;
import io.student.rangiffler.model.TestUser;
import io.student.rangiffler.ui.page.LoginPage;
import io.student.rangiffler.ui.page.RegisterPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.utils.RandomDataUtils.randomPassword;
import static io.student.rangiffler.utils.RandomDataUtils.randomUsername;

@Tag("deep")
@UsePlaywright
final class RegistrationTest {

  @Test
  void letsNewUserSignInRightAfterRegistration(Page page) {
    try (UserFixture fixture = new UserFixture(new TestUser(randomUsername(), randomPassword()))) {
      TestUser user = fixture.user();
      LoginPage login = new RegisterPage(page)
          .open()
          .fillRegistrationForm(user.username(), user.password())
          .submit()
          .checkThatRegistrationSucceeded()
          .goToSignIn()
          .login();
      login.signIn(user.username(), user.password())
          .checkThatMainElementsVisible()
          .header()
          .goToProfile()
          .checkThatUsernameIs(user.username());
    }
  }
}

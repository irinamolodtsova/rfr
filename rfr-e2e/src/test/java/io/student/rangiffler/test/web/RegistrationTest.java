package io.student.rangiffler.test.web;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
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
    String username = randomUsername();
    String password = randomPassword();
    LoginPage login = new RegisterPage(page)
        .open()
        .fillRegistrationForm(username, password)
        .submit()
        .goToSignIn()
        .login();
    login.signIn(username, password)
        .header()
        .checkThatUserIsSignedIn();
  }
}

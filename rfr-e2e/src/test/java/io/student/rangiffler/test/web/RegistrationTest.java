package io.student.rangiffler.test.web;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.config.BrowserOptions;
import io.student.rangiffler.ui.page.LoginPage;
import io.student.rangiffler.ui.page.RegisterPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

@Tag("deep")
@UsePlaywright(BrowserOptions.class)
final class RegistrationTest {

  @Test
  void letsNewUserSignInRightAfterRegistration(Page page) {
    String username = "lynx." + UUID.randomUUID().toString().substring(0, 11);
    String password = UUID.randomUUID().toString().substring(0, 5) + "zR";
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

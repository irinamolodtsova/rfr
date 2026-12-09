package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LoginPage {

  private static final String BAD_CREDENTIALS = "Неверные учетные данные пользователя";

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator signInButton;
  private final Locator errorMessage;

  public LoginPage(Page page) {
    this.page = page;
    this.usernameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username"));
    this.passwordInput = page.getByPlaceholder("Type your password");
    this.signInButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign in"));
    this.errorMessage = page.locator(".form__error");
  }

  @Step("Ввести имя пользователя {username}")
  public LoginPage setUsername(String username) {
    usernameInput.fill(username);
    return this;
  }

  @Step("Ввести пароль")
  public LoginPage setPassword(String password) {
    passwordInput.fill(password);
    return this;
  }

  @Step("Нажать «Sign in»")
  public LoginPage submit() {
    signInButton.click();
    return this;
  }

  @Step("Войти как пользователь {username}")
  public MainPage signIn(String username, String password) {
    setUsername(username).setPassword(password).submit();
    return new MainPage(page);
  }

  @Step("Войти как пользователь {username} и открыть профиль")
  public ProfilePage signInToProfile(String username, String password) {
    return signIn(username, password)
        .checkThatMainElementsVisible()
        .header()
        .goToProfile();
  }

  @Step("Проверить, что показана ошибка «" + BAD_CREDENTIALS + "»")
  public LoginPage checkThatErrorIsShown() {
    assertThat(errorMessage).hasText(BAD_CREDENTIALS);
    return this;
  }
}

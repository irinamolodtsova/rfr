package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

public final class LandingPage {

  public static final String URL = TestConfig.frontUrl() + "/";

  private final Page page;
  private final Locator loginButton;

  public LandingPage(Page page) {
    this.page = page;
    this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
  }

  @Step("Открыть стартовую страницу")
  public LandingPage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Нажать «Login»")
  public LoginPage login() {
    loginButton.click();
    return new LoginPage(page);
  }
}

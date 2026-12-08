package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.Header;

public final class MainPage {

  public static final String URL = TestConfig.frontUrl() + "/my-travels";

  private final Page page;
  private final Header header;

  public MainPage(Page page) {
    this.page = page;
    this.header = new Header(page);
  }

  @Step("Открыть главную страницу")
  public MainPage open() {
    page.navigate(URL);
    return this;
  }

  public Header header() {
    return header;
  }
}

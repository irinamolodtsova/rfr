package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.Header;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class MainPage {

  public static final String URL = TestConfig.frontUrl() + "/my-travels";

  private final Page page;
  private final Header header;
  private final Locator travelsMap;
  private final Locator photos;
  private final Locator onlyMyTravelsButton;
  private final Locator withFriendsButton;
  private final Locator addPhotoButton;

  public MainPage(Page page) {
    this.page = page;
    this.header = new Header(page);
    this.travelsMap = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Travels map").setExact(true));
    this.photos = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Photos").setExact(true));
    this.onlyMyTravelsButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Only my travels").setExact(true));
    this.withFriendsButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("With friends").setExact(true));
    this.addPhotoButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add photo").setExact(true));
  }

  @Step("Открыть главную страницу")
  public MainPage open() {
    page.navigate(URL);
    return this;
  }

  public Header header() {
    return header;
  }

  @Step("Проверить, что на главной странице показаны карта путешествий и фото пользователя")
  public MainPage checkThatMainElementsVisible() {
    assertThat(travelsMap).isVisible();
    assertThat(photos).isVisible();
    assertThat(onlyMyTravelsButton).hasAttribute("aria-pressed", "true");
    assertThat(withFriendsButton).isVisible();
    assertThat(addPhotoButton).isVisible();
    return this;
  }
}

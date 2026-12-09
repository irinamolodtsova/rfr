package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import java.nio.file.Path;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class ProfilePage {

  public static final String URL = TestConfig.frontUrl() + "/profile";

  private static final String PROFILE_UPDATED = "Your profile is successfully updated";

  private final Page page;
  private final Locator usernameInput;
  private final Locator firstnameInput;
  private final Locator surnameInput;
  private final Locator locationCombobox;
  private final Locator locationOptions;
  private final Locator avatarFileInput;
  private final Locator saveButton;
  private final Locator resetButton;
  private final Locator profileUpdatedAlert;
  private final Locator avatarImage;

  public ProfilePage(Page page) {
    this.page = page;
    this.usernameInput = page.getByLabel("Username", new Page.GetByLabelOptions().setExact(true));
    this.firstnameInput = page.getByLabel("First Name", new Page.GetByLabelOptions().setExact(true));
    this.surnameInput = page.getByLabel("Surname", new Page.GetByLabelOptions().setExact(true));
    this.locationCombobox = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Location").setExact(true));
    this.locationOptions = page.getByRole(AriaRole.OPTION);
    this.avatarFileInput = page.getByLabel("Update avatar", new Page.GetByLabelOptions().setExact(true));
    this.saveButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save").setExact(true));
    this.resetButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Reset").setExact(true));
    this.profileUpdatedAlert = page.getByRole(AriaRole.ALERT);
    this.avatarImage = page.locator("main img[src^='data:image/']");
  }

  @Step("Открыть профиль")
  public ProfilePage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Обновить страницу профиля")
  public ProfilePage reload() {
    page.reload();
    return this;
  }

  @Step("Проверить, что в профиле указано имя пользователя {username}")
  public ProfilePage checkThatUsernameIs(String username) {
    assertThat(usernameInput).hasValue(username);
    return this;
  }

  @Step("Проверить, что в профиле указано имя {firstname}")
  public ProfilePage checkThatFirstnameIs(String firstname) {
    assertThat(firstnameInput).hasValue(firstname);
    return this;
  }

  @Step("Проверить, что в профиле указана фамилия {surname}")
  public ProfilePage checkThatSurnameIs(String surname) {
    assertThat(surnameInput).hasValue(surname);
    return this;
  }

  @Step("Проверить, что в профиле выбрана страна {country}")
  public ProfilePage checkThatLocationIs(String country) {
    assertThat(locationCombobox).hasText(country);
    return this;
  }

  @Step("Проверить, что аватар обновлён")
  public ProfilePage checkThatAvatarIsUpdated() {
    assertThat(avatarImage).isVisible();
    return this;
  }

  @Step("Проверить, что профиль обновлён")
  public ProfilePage checkThatProfileUpdated() {
    assertThat(profileUpdatedAlert).hasText(PROFILE_UPDATED);
    return this;
  }

  @Step("Ввести имя {firstname}")
  public ProfilePage setFirstname(String firstname) {
    firstnameInput.fill(firstname);
    return this;
  }

  @Step("Ввести фамилию {surname}")
  public ProfilePage setSurname(String surname) {
    surnameInput.fill(surname);
    return this;
  }

  @Step("Выбрать страну {country}")
  public ProfilePage setLocation(String country) {
    locationCombobox.click();
    locationOptions
        .filter(new Locator.FilterOptions().setHas(
            page.getByRole(AriaRole.IMG, new Page.GetByRoleOptions().setName(country).setExact(true))))
        .click();
    return this;
  }

  @Step("Загрузить аватар из {filePath}")
  public ProfilePage setAvatar(Path filePath) {
    avatarFileInput.setInputFiles(filePath);
    return this;
  }

  @Step("Нажать «Save»")
  public ProfilePage save() {
    saveButton.click();
    return this;
  }

  @Step("Нажать «Reset»")
  public ProfilePage reset() {
    resetButton.click();
    return this;
  }

  @Step("Заполнить форму профиля: имя {firstname}, фамилия {surname}, страна {country}")
  public ProfilePage fillProfileForm(String firstname, String surname, String country) {
    return setFirstname(firstname)
        .setSurname(surname)
        .setLocation(country);
  }
}

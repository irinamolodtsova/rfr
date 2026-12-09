package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestFiles;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.Test;

import static io.student.rangiffler.utils.RandomDataUtils.randomFirstname;
import static io.student.rangiffler.utils.RandomDataUtils.randomSurname;

@UsePlaywright
final class ProfileTest {

  private static final String SAVED_COUNTRY = "France";
  private static final String CHANGED_COUNTRY = "Germany";

  @Test
  void savesFirstname(@User TestUser user, Page page) {
    String firstname = randomFirstname();
    new LandingPage(page)
        .open()
        .login()
        .signInToProfile(user.username(), user.password())
        .setFirstname(firstname)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatFirstnameIs(firstname);
  }

  @Test
  void savesSurname(@User TestUser user, Page page) {
    String surname = randomSurname();
    new LandingPage(page)
        .open()
        .login()
        .signInToProfile(user.username(), user.password())
        .setSurname(surname)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatSurnameIs(surname);
  }

  @Test
  void savesLocation(@User TestUser user, Page page) {
    new LandingPage(page)
        .open()
        .login()
        .signInToProfile(user.username(), user.password())
        .setLocation(SAVED_COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatLocationIs(SAVED_COUNTRY);
  }

  @Test
  void savesAvatar(@User TestUser user, Page page) {
    new LandingPage(page)
        .open()
        .login()
        .signInToProfile(user.username(), user.password())
        .setAvatar(TestFiles.AVATAR)
        .save()
        .checkThatProfileUpdated()
        .reload()
        .checkThatAvatarIsUpdated();
  }

  @Test
  void resetRestoresSavedValues(@User TestUser user, Page page) {
    String firstname = randomFirstname();
    String surname = randomSurname();
    new LandingPage(page)
        .open()
        .login()
        .signInToProfile(user.username(), user.password())
        .fillProfileForm(firstname, surname, SAVED_COUNTRY)
        .save()
        .checkThatProfileUpdated()
        .setFirstname(randomFirstname())
        .setSurname(randomSurname())
        .setLocation(CHANGED_COUNTRY)
        .reset()
        .checkThatFirstnameIs(firstname)
        .checkThatSurnameIs(surname)
        .checkThatLocationIs(SAVED_COUNTRY);
  }
}

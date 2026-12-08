---
name: rfr-page-object
description: Создание и изменение Page Object и компонентов для UI-тестов rfr-e2e (Playwright Java). Используй, когда нужно описать новую страницу или общий блок интерфейса, добавить в PO действие, локатор или проверку, либо привести существующий PO к правилам проекта.
---

# Page Object и компоненты в rfr-e2e

## Где лежат файлы

- Страницы: `rfr-e2e/src/test/java/io/student/rangiffler/ui/page/`, пакет `io.student.rangiffler.ui.page`.
- Компоненты (общая логика нескольких страниц: шапка, боковое меню, таблица людей, вкладки и т. п.):
  `rfr-e2e/src/test/java/io/student/rangiffler/ui/component/`, пакет `io.student.rangiffler.ui.component`.

## Порядок работы

1. Изучи страницу: живой снимок через Playwright MCP (`browser_snapshot`) или исходник
   (`rfr-gql-client/src/components`, `rfr-auth/src/main/resources/templates`). Локаторы бери только из того, что реально видел.
2. Проверь `ui/component`: если нужный блок уже описан, используй его, а не дублируй локаторы.
3. Напиши или измени класс по правилам ниже.
4. Скомпилируй: `./gradlew :rfr-e2e:compileTestJava`. Тесты без разрешения пользователя не запускай.
5. Пройди чек-лист в конце.

## Правила класса

- Класс `public final`. Наследование запрещено (ни `extends`, ни базовых страниц): общую логику выноси в компонент
  и подключай композицией.
- Страница имеет `public static final String URL`. Это единственное поле, которое не `private final`.
  Адрес строится только из `io.student.rangiffler.config.TestConfig`, хосты в PO не пишутся:
  `TestConfig.frontUrl() + "/my-travels"` для фронтенда, `TestConfig.authUrl() + "/register"` для `rfr-auth`.
- Если прямой переход на страницу запрещён или ломает сценарий, `URL` и `open()` у неё нет.
  Пример: `LoginPage` — форма `rfr-auth` открывается только из OAuth-потока по кнопке «Login» на `LandingPage`;
  при прямом открытии `http://localhost:9001/login` после входа пользователь не вернётся во фронтенд.
- У компонента `URL` нет: он не открывается сам по себе.
- Все остальные поля — `private final`.
- Конструктор принимает только `Page` и больше ничего. Это касается и компонентов.
- Все локаторы — поля `private final Locator`, которые инициализируются в конструкторе из `page`.
  Если локатор зависит от параметра (строка таблицы по имени пользователя), в поле храни базовый локатор,
  а в методе уточняй его: `rows.filter(new Locator.FilterOptions().setHasText(username))`.
  Новые локаторы из `page` внутри методов не создавай.
- Компонент подключается полем `private final Header header;` (создаётся в конструкторе `new Header(page)`)
  и открывается тесту геттером `public Header header() { return header; }`. Это единственный вид метода,
  который возвращает не `this` и не новую страницу. Геттер компонента не помечается `@Step`:
  он ничего не делает на странице и дал бы пустой шаг в отчёте.
- Комментарии и Javadoc не пишутся (правило проекта из `CLAUDE.md`).

## Выбор локатора

По убыванию предпочтения: `getByRole` с именем → `getByLabel` / `getByPlaceholder` → `getByText` → `getByTestId` → CSS.
Учитывай особенности, найденные при исследовании (`docs/exploration/l01/README.md`): у поля пароля в `rfr-auth`
доступное имя «Password Show password», поэтому его ищут по подсказке `getByPlaceholder("Type your password")`.

## Правила методов

- Каждый публичный метод, кроме геттеров компонентов, помечен `@Step` (`io.qameta.allure.Step`) с текстом на русском.
  Параметры подставляй через `{имя}`: `@Step("Ввести имя пользователя {username}")`.
  Пароли и другие секреты в текст шага не подставляй.
- Действие возвращает `this`, если остаёмся на той же странице, или `new ДругаяСтраница(page)`,
  если после действия ожидается переход.
- Страница со своим `URL` имеет метод `open()`: `page.navigate(URL); return this;`. Без `URL` нет и `open()`:
  на такую страницу тест попадает только через действие другой страницы.
- Если несколько действий объединены одним бизнес-смыслом (заполнить все поля формы регистрации, войти),
  добавь метод, который вызывает атомарные методы по порядку, например
  `fillRegistrationForm(username, password)` или `signIn(username, password)`. Атомарные методы остаются публичными.

## Проверки

- Все проверки живут в PO или компоненте, в методах с именем `checkThat...`
  (`checkThatRegistrationSucceeded`, `checkThatFriendIsListed(String username)`).
- Внутри — только web-first assertions Playwright: `assertThat(locator).isVisible()`, `.hasText(...)`,
  `.hasCount(...)`, `assertThat(page).hasURL(...)` (`com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat`).
- Никакой логики: без `if`, циклов, вычислений, `try/catch`, ожиданий и чтения значений (`textContent()`, `isVisible()`).
  Допустимо только уточнить локатор поля (`filter`) и вызвать assertion.
- Метод проверки тоже помечен `@Step` и возвращает `this`.
- JUnit, AssertJ и Hamcrest в PO не используются.

## Что запрещено в PO и компонентах

PO работает только с `Page` и `Locator`. Запрещено:

- сеть: `page.request()`, `APIRequestContext`, `page.route(...)`, `waitForResponse`, HTTP-клиенты, GraphQL-вызовы;
- база данных: JDBC, JPA, репозитории, SQL;
- файлы, переменные окружения и системные свойства (`Files`, `System.getenv`, `System.getProperty`);
- генерация тестовых данных, случайные значения, логирование;
- `Thread.sleep`, `page.waitForTimeout` и любые паузы;
- любые другие зависимости, кроме `Page`, `Locator`, `AriaRole` и опций Playwright, `PlaywrightAssertions`, `@Step`
  и `TestConfig` (только для `URL`).

Подготовка данных, работа с API и базой — забота теста и отдельных клиентов, а не PO.

## Пример страницы

```java
package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class RegisterPage {

  public static final String URL = TestConfig.authUrl() + "/register";

  private final Page page;
  private final Locator usernameInput;
  private final Locator passwordInput;
  private final Locator passwordSubmitInput;
  private final Locator signUpButton;
  private final Locator congratulation;
  private final Locator signInLink;

  public RegisterPage(Page page) {
    this.page = page;
    this.usernameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username"));
    this.passwordInput = page.getByPlaceholder("Type your password");
    this.passwordSubmitInput = page.getByPlaceholder("Repeat your password");
    this.signUpButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign up"));
    this.congratulation = page.getByText("Congratulations! You've registered!");
    this.signInLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Sign in"));
  }

  @Step("Открыть страницу регистрации")
  public RegisterPage open() {
    page.navigate(URL);
    return this;
  }

  @Step("Ввести имя пользователя {username}")
  public RegisterPage setUsername(String username) {
    usernameInput.fill(username);
    return this;
  }

  @Step("Ввести пароль")
  public RegisterPage setPassword(String password) {
    passwordInput.fill(password);
    return this;
  }

  @Step("Повторить пароль")
  public RegisterPage setPasswordSubmit(String password) {
    passwordSubmitInput.fill(password);
    return this;
  }

  @Step("Заполнить форму регистрации для пользователя {username}")
  public RegisterPage fillRegistrationForm(String username, String password) {
    return setUsername(username)
        .setPassword(password)
        .setPasswordSubmit(password);
  }

  @Step("Нажать «Sign up»")
  public RegisterPage submit() {
    signUpButton.click();
    return this;
  }

  @Step("Перейти ко входу по ссылке «Sign in»")
  public LandingPage goToSignIn() {
    signInLink.click();
    return new LandingPage(page);
  }

  @Step("Проверить, что регистрация прошла успешно")
  public RegisterPage checkThatRegistrationSucceeded() {
    assertThat(congratulation).isVisible();
    return this;
  }
}
```

## Пример компонента

```java
package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.ui.page.LandingPage;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class Header {

  private final Page page;
  private final Locator logoutButton;

  public Header(Page page) {
    this.page = page;
    this.logoutButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Logout"));
  }

  @Step("Выйти из приложения")
  public LandingPage logout() {
    logoutButton.click();
    return new LandingPage(page);
  }

  @Step("Проверить, что пользователь вошёл в приложение")
  public Header checkThatUserIsSignedIn() {
    assertThat(logoutButton).isVisible();
    return this;
  }
}
```

## Чек-лист перед завершением

- [ ] Класс `public final`, без `extends`, лежит в `ui/page` или `ui/component`.
- [ ] У страницы есть `public static final String URL` и `open()`, если на неё разрешён прямой переход; остальные поля `private final`.
- [ ] Конструктор принимает только `Page`; все локаторы — поля, созданные в конструкторе.
- [ ] Каждый публичный метод, кроме геттеров компонентов, помечен `@Step` с текстом на русском, без паролей в тексте.
- [ ] Действия возвращают `this` или новую страницу; доступ к компоненту — единственное исключение.
- [ ] Проверки только в `checkThat...`, внутри только web-first assertions.
- [ ] Для связанных действий есть бизнес-метод (`fill...Form`, `signIn`).
- [ ] Нет сети, базы, файлов, пауз, случайных данных и комментариев.
- [ ] `./gradlew :rfr-e2e:compileTestJava` проходит.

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
- Страница имеет `public static final String URL` — единственное публичное поле.
  Адрес строится только из `io.student.rangiffler.config.TestConfig`, хосты в PO не пишутся:
  `TestConfig.frontUrl() + "/my-travels"` для фронтенда, `TestConfig.authUrl() + "/register"` для `rfr-auth`.
- Ожидаемые тексты страницы (тосты, сообщения об успехе и ошибках) — знание PO: храни их
  в `private static final String` в классе страницы. Тест такие тексты не передаёт.
- Если прямой переход на страницу запрещён или ломает сценарий, `URL` и `open()` у неё нет.
  Пример — `LoginPage`: подробности в `references/application-notes.md#loginpage`.
- У компонента `URL` нет: он не открывается сам по себе.
- Все остальные поля-локаторы — `private final`; текстовые константы — `private static final`.
- Конструктор страницы принимает только `Page`. Конструктор компонента — `Page` для глобального блока
  (шапка, меню) или `Locator root` для повторяющегося блока (карточка, строка таблицы, модалка).
  В компоненте с `root` все локаторы ищутся от `root`, а не от `page`; страница создаёт его от локатора
  конкретного блока.
- Все локаторы — поля `private final Locator`, которые инициализируются в конструкторе из `page` или `root`.
  Если локатор зависит от параметра (строка таблицы по имени пользователя), в поле храни базовый локатор,
  а в методе уточняй его: `rows.filter(new Locator.FilterOptions().setHasText(username))`.
  Новые локаторы из `page` или `root` внутри методов не создавай.
- Компонент подключается полем `private final Header header;` (глобальный — `new Header(page)`)
  и открывается тесту геттером `public Header header() { return header; }`. Геттер компонента
  не помечается `@Step`: он ничего не делает на странице и дал бы пустой шаг в отчёте.
- Повторяющийся блок (строка таблицы, карточка) описывается компонентом с `Locator root`; страница
  или другой компонент возвращает его фабричным методом от локатора конкретного блока:
  `public UserRow row(String username) { return new UserRow(rows.filter(...)); }`.
  Геттер — для единственного компонента страницы, фабричный метод — для scoped-компонента.
  Остальные методы возвращают `this` или новую страницу.
- Комментарии и Javadoc не пишутся (правило проекта из `CLAUDE.md`).

## Выбор локатора

По убыванию предпочтения: `getByRole` с именем → `getByLabel` / `getByPlaceholder` → `getByText` → `getByTestId` → CSS.
Особенности полей и компонентов, найденные при исследовании, собраны в `references/application-notes.md`.

- Для MUI `Select` базовый локатор списка храни в поле конструктора, а в методе выбора уточняй его
  через `filter(...)`. Шаблон с флагом страны — в `references/application-notes.md#mui-select`.

## Правила методов

- Каждый публичный метод, кроме геттеров компонентов, помечен `@Step` (`io.qameta.allure.Step`) с текстом на русском.
  Параметры подставляй через `{имя}`: `@Step("Ввести имя пользователя {username}")`.
  Пароли и другие секреты в текст шага не подставляй.
- Действие возвращает `this`, если остаёмся на той же странице, или `new ДругаяСтраница(page)`,
  если после действия ожидается переход.
- Параметры — данные, а не локаторы: `String`, примитивы, `Path` для файловой фикстуры, существующий
  enum или модель предметной области (например, из `data`). Не создавай DTO/enum внутри `ui` и не плоди
  перегрузки: если параметров больше трёх или набор значений фиксирован, используй существующую модель/enum.
- Возврат — `this`, новая страница или компонент: геттер для единственного компонента страницы,
  фабричный метод для scoped-компонента повторяющегося блока. `Locator`, `String`, `boolean` и другие
  значения из PO не возвращай: для проверок есть `checkThat...`, для локаторов — поля.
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
- Ожидаемый текст или сигнал страницы — знание PO: `checkThat...` сам знает текст и ссылается на
  `private static final String`; литерал в методе проверки не пиши. Тест передаёт только данные
  (`checkThatFirstnameIs("Ivan")`), но не копирайт страницы.
- Результат действия, меняющего данные, подтверждай web-first проверкой видимого сигнала (тост, сообщение
  об успехе), а не ожиданием ответа сети и не паузой. Действие только нажимает кнопку, ожидание живёт
  в `checkThat...`. `reload()` — метод PO, возвращает `this`; тест вызывает его явно после успешной
  `checkThat...`, а не внутри действия.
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

  private static final String REGISTRATION_SUCCEEDED = "Congratulations! You've registered!";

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
    this.congratulation = page.getByText(REGISTRATION_SUCCEEDED);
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

## Тесты

- Не добавляй в тестовые классы теги и другие аннотации, влияющие на запуск (`@Tag`, `@Disabled`, и т. п.),
  без явного запроса пользователя. Например, `@Tag("deep")` ставится только по просьбе.
- Тест не знает локаторов и ожидаемых текстов страницы: он передаёт только данные (`Ivan`, `France`, значения полей)
  и вызывает методы PO.
- В тесте нет приватных методов-обёрток над PO (`login(page)`, `profile(page, user)`): сценарий собирается
  из публичных методов PO. Если цепочка повторяется и имеет бизнес-смысл, вынеси её в метод PO
  (`signInToProfile`), а не в helper теста.
- Файловые фикстуры (аватар и т. п.) резолвятся в тестовой утилите данных (`data/TestFiles`): classpath-ресурс
  превращается в готовый `Path`. В тесте нет `getResource`, `Path.of` и обработки `URISyntaxException`;
  в PO передаётся готовый `Path` (`setAvatar(Path)`). PO не строит пути к ресурсам и не читает файлы.
- Значения, заданные постановкой (например, страна в сценарии смены страны), детерминированы:
  не рандомизируй их. Random — только для свободных полей, где задача не фиксирует значение.

## Чек-лист перед завершением

- [ ] Класс `public final`, без `extends`, лежит в `ui/page` или `ui/component`.
- [ ] У страницы есть `public static final String URL` и `open()`, если на неё разрешён прямой переход;
      остальные поля-локаторы `private final`, текстовые константы `private static final`.
- [ ] Конструктор страницы — только `Page`; компонент — `Page` или `Locator root`; все локаторы — поля,
      созданные в конструкторе.
- [ ] Повторяющийся блок — компонент с `Locator root`; локаторы ищутся от `root`, страница передаёт
      локатор конкретного блока через геттер или фабричный метод.
- [ ] Ожидаемые тексты страницы — `private static final String`; в конструкторе и `checkThat...` нет литералов.
- [ ] В тесте нет приватных обёрток над PO; повторяющийся бизнес-сценарий вынесен в метод PO.
- [ ] Файловая фикстура резолвится в тестовой утилите, в PO передан готовым `Path`.
- [ ] Значения, зафиксированные постановкой, не рандомизированы.
- [ ] Каждый публичный метод, кроме геттеров компонентов, помечен `@Step` с текстом на русском, без паролей в тексте.
- [ ] Действия возвращают `this` или новую страницу; компонент — геттер или фабричный метод scoped-компонента.
- [ ] Параметры методов — данные; возвраты — `this`, новая страница или компонент.
- [ ] Проверки только в `checkThat...`, внутри только web-first assertions.
- [ ] Для `combobox` базовый локатор option — поле, в методе только `filter`.
- [ ] Результат изменяющего действия подтверждён web-first проверкой сигнала, без сети и пауз.
- [ ] `reload()` — метод PO, возвращает `this`, вызывается после успешной проверки сигнала.
- [ ] Для связанных действий есть бизнес-метод (`fill...Form`, `signIn`).
- [ ] В PO нет сети, базы, файлов, пауз и случайных данных; комментариев нет в коде.
- [ ] `./gradlew :rfr-e2e:compileTestJava` проходит.

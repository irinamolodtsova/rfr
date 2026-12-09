# Особенности приложения

## LoginPage

Форма `rfr-auth` открывается только из OAuth-потока по кнопке «Login» на `LandingPage`.
Прямой переход на `http://localhost:9001/login` ломает сценарий: после входа пользователь
не возвращается во фронтенд. Поэтому у `LoginPage` нет `URL` и `open()`.

## Password field

У поля пароля в `rfr-auth` доступное имя — «Password Show password», поэтому
`getByRole(TEXTBOX, name("Password"))` может не сработать. Используй
`getByPlaceholder("Type your password")`.

## MUI Select

Для MUI `Select` базовый локатор списка храни в поле конструктора:

```java
private final Locator locationOptions = page.getByRole(AriaRole.OPTION);
```

В методе выбора уточняй его через `filter(...)`. Если option различается вложенным элементом
(флаг `IMG` с `alt`, равным названию страны), `has`-локатор создаётся прямо в `filter` —
это единственное допустимое создание локатора в методе: он не сохраняется в поле.

```java
@Step("Выбрать страну {country}")
public ProfilePage setLocation(String country) {
  locationCombobox.click();
  locationOptions
      .filter(new Locator.FilterOptions().setHas(
          page.getByRole(AriaRole.IMG, new Page.GetByRoleOptions().setName(country).setExact(true))))
      .click();
  return this;
}
```

Снимок исследования: `docs/lessons/01/ui-snapshot.md`.

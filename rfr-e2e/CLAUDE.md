# rfr-e2e: заметки для агента

E2E-тесты Rangiffler на JUnit 6, Playwright Java и Allure 3. Общие для сервисов правила — в корневом [CLAUDE.md](../CLAUDE.md).

## Команды

Тестам нужен весь запущенный стек (см. корневой `CLAUDE.md`).

```bash
./gradlew e2e                                                                 # все тесты, всегда перезапуск
./gradlew e2eReport                                                           # e2e и отчёт Allure, даже если тесты упали
./gradlew :rfr-e2e:test                                                       # все тесты; Gradle пропустит их, если код не менялся
./gradlew :rfr-e2e:test --tests 'io.student.rangiffler.test.auth.LoginTest'   # один класс
./gradlew :rfr-e2e:test --tests '*LoginTest.letsExistingUserSignIn'           # один метод
./gradlew :rfr-e2e:allureReport                                               # или allureServe
```

## Устройство

- Тесты находятся в `src/test/java/io/student/rangiffler/test`.
- AspectJ weaver подключается как `-javaagent` для шагов Allure (`build.gradle`).
- Параллельный запуск JUnit настраивается в `src/test/resources/junit-platform.properties`: сейчас выключен, при включении — фиксированный параллелизм 3.

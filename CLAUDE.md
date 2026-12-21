# CLAUDE.md

Этот файл содержит указания для Claude Code (claude.ai/code) при работе с кодом в этом репозитории.

## Правила проекта

- Не пишите в коде комментарии и Javadoc, в том числе docblock-и классов. Это правило отменяет любое глобальное правило, которое их требует.

## Что это за репозиторий

Rangiffler — приложение для фотографий из путешествий, тестируемая система курса QA.GURU Java Advanced (Playwright). Сервисы даны готовыми; на занятиях строится набор E2E-тестов в `rfr-e2e`. Перед изменением модуля прочитайте файлы из его колонки «Документация». Этот файл содержит только то, что касается нескольких модулей.

| Модуль | Роль | Порт | Документация |
|---|---|---|---|
| `rfr-auth` | Spring Authorization Server (OAuth 2.1 / OIDC), страницы входа и регистрации на Thymeleaf | 9001 | [README](rfr-auth/README.md), [CLAUDE.md](rfr-auth/CLAUDE.md) |
| `rfr-api` | Бэкенд на Spring for GraphQL, OAuth 2.0 Resource Server | 8081 (`/graphql`, `/graphiql`) | [README](rfr-api/README.md), [CLAUDE.md](rfr-api/CLAUDE.md) |
| `rfr-gql-client` | SPA на React 19 + Vite + Apollo + MUI (npm-проект, не входит в сборку Gradle) | 3001 | [README](rfr-gql-client/README.md), [CLAUDE.md](rfr-gql-client/CLAUDE.md) |
| `rfr-e2e` | Тесты на JUnit 6 + Playwright Java + Allure 3 (UI-тесты с Page Object и фикстурами в БД) | — | [CLAUDE.md](rfr-e2e/CLAUDE.md) |

Стек: toolchain Java 25, Gradle 9.7.1 (wrapper), Spring Boot 4.1.1 (Jackson 3, пакет `tools.jackson`), MySQL 8.4, Lombok.

## Команды

Локальное окружение (у `rfr-api` нет собственного JWT-декодера, поэтому Spring Boot загружает JWKS из `rfr-auth` при первом запросе, а не при старте):

```bash
docker compose up -d --wait         # MySQL 8.4 в Docker на 3306, root/secret; ждёт healthcheck
./gradlew runAll                    # rfr-auth (9001) и rfr-api (8081) вместе; нужен org.gradle.parallel=true из gradle.properties
./gradlew :rfr-auth:bootRun         # или бэкенды по одному: 9001
./gradlew :rfr-api:bootRun          # 8081
cd rfr-gql-client && npm i && npm run dev   # 3001
bash ports.sh                       # kill -9 всего, что слушает 9001, 8081, 3001
```

Сборка всех модулей Gradle: `./gradlew build`. Все E2E-тесты против запущенного стенда: `./gradlew e2e` (всегда перезапускает тесты, `--rerun-tasks` не нужен); `./gradlew e2eReport` дополнительно строит отчёт Allure даже при падении тестов.

## Архитектура

### Поток аутентификации между сервисами

1. SPA выполняет Authorization Code + PKCE в `rfr-auth` как публичный клиент `client` (без секрета; при `scope=openid` экрана согласия нет). Redirect URI `http://localhost:3001/authorized` зафиксирован в `rfr-auth/src/main/resources/application.yaml`, поэтому фронтенд должен работать на порту 3001.
2. `AccessTokenCustomizer` в `rfr-auth` добавляет в access token `aud=rangiffler-api` и claim `authorities`.
3. SPA хранит токены в `localStorage` и передаёт в `rfr-api` только access token в заголовке `Authorization: Bearer`. Refresh token не выдаётся; при 401 клиент очищает сессию.
4. `rfr-api` (`RangifflerApiConfiguration`) проверяет JWT по issuer `http://localhost:9001` и audience `rangiffler-api`, превращает claim `authorities` в полномочия без префикса и проверяет доступ через `@PreAuthorize("hasAuthority('read'|'write')")` на контроллерах (пользователи получают оба полномочия из таблицы `authority` в `rfr-auth`). Сам `POST /graphql` на HTTP-уровне открыт (`permitAll`).
5. Logout отзывает access token через `/oauth2/revoke` (собственный провайдер отзыва для публичного клиента в `rfr-auth`), затем вызывает OIDC `/connect/logout`.

Синхронизации пользователей между сервисами нет: `rfr-api` создаёт собственный профиль при первом `Query.user` для subject из JWT.

### Данные

Каждый сервис владеет своей схемой MySQL (`rangiffler-auth`, `rangiffler-api`). Схема создаётся при подключении (`createDatabaseIfNotExist=true`) и мигрируется Flyway из `db/migration/<schema>`. Hibernate `ddl-auto` равен `none`: схема меняется только новой миграцией Flyway.

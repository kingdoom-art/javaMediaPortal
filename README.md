# javaMediaPortal

REST API медиапортала для статей, видео, подкастов, эпизодов и вложенных комментариев. Приложение написано на Java 21 и Spring Boot 4.2.1. Контент хранится в PostgreSQL (в демонстрационном профиле — в H2), комментарии — в MongoDB.

## Устройство и архитектура

Приложение запускается из `src/main/java/org/example/javamediaportal/app/JavaMediaPortalApplication.java`. Пакеты разделены по ответственности:

- `api/controller` — HTTP-эндпоинты; `api/dto/request` и `api/dto/responce` — входные и выходные DTO, `api/error` — единый обработчик ошибок валидации и бизнес-исключений.
- `service` — операции с контентом и комментариями, проверка существования связанного контента и правила работы с эпизодами.
- `entity` и JPA-репозитории в `repository` — статьи, видео, подкасты и эпизоды в SQL-базе. Подкаст связан с эпизодами; при удалении подкаста его эпизоды удаляются каскадно.
- `mongo/entity`, `mongo/config` и `CommentRepository` — документы комментариев, MongoDB-репозиторий и миграции Mongock. Комментарий содержит тип и UUID контента, а также `parentId` для вложенных ответов; связь с SQL-контентом проверяется сервисом приложения, а не внешним ключом БД.

Путь запроса: HTTP-контроллер → сервис → соответствующий репозиторий → PostgreSQL или MongoDB. Контроллеры принимают DTO и возвращают DTO, не отдавая сущности БД напрямую. Для SQL-схемы используется Flyway (`src/main/resources/db/migration`), Hibernate проверяет соответствие схемы (`ddl-auto=validate`), но не создаёт таблицы. Для MongoDB Mongock создаёт индексы коллекции `comments` по контенту, родителю и дате создания. Для сокращения шаблонного кода сущностей используется Lombok.

Основные маршруты: `/api/articles`, `/api/videos`, `/api/podcasts`, `/api/podcasts/{podcastId}/episodes` и `/api/comments`. Статьи, видео и подкасты поддерживают создание, чтение, изменение и удаление; эпизоды можно добавить, удалить и перенести между подкастами. Комментарии поддерживают ответы любой глубины и получение дерева для `ARTICLE`, `VIDEO`, `PODCAST` и `EPISODE`.

## Требования

- Для сборки, тестов и локального запуска: JDK 21 и доступ к Maven Central при первом скачивании зависимостей. Отдельно устанавливать Gradle не нужно: используйте `./gradlew` (на Windows — `gradlew.bat`).
- Для запуска через Compose: Docker с плагином Docker Compose, доступные ресурсы для контейнеров PostgreSQL 16, MongoDB 8 и приложения, свободный порт `8080` на хосте.
- Для локальной работы эндпоинтов комментариев дополнительно требуется доступная MongoDB и её адрес в `MONGODB_URI`.

## Запуск с PostgreSQL и MongoDB через Docker Compose

Это основной способ запустить полный стек приложения. Создайте в корне проекта `.env` и замените примерные пароли на собственные **до первого запуска**:

```bash
cp .env.example .env
# Отредактируйте .env: POSTGRES_PASSWORD и APP_DB_PASSWORD
```

В `.env` задаются `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` (инициализация PostgreSQL), `APP_DB_USER`, `APP_DB_PASSWORD` (отдельный пользователь приложения) и необязательный `MONGO_DATABASE` (по умолчанию `media_comments`). Compose передаёт приложению `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `MONGODB_URI` и настройки схемы `media_content`; вручную экспортировать эти переменные для Compose не нужно. Файл `.env` не следует публиковать или коммитить. Если каталог `postgres-data` уже существует, изменение паролей в `.env` само по себе **не меняет** учётные записи ранее инициализированной базы.

```bash
docker compose up --build -d
docker compose logs -f app
```

Compose сначала дожидается готовности PostgreSQL и MongoDB, затем запускает приложение на `http://localhost:8080`. Проверить работу можно запросом `http://localhost:8080/api/articles`. На сервере вместо `localhost` используйте адрес сервера и настройте сетевой доступ отдельно. Порт `8080` публикуется наружу; перед размещением в общедоступной сети настройте ограничения доступа, секреты и HTTPS на уровне окружения/прокси. В текущей конфигурации Swagger/OpenAPI включены и не защищены приложением.

При первом создании базы `docker/postgres/init-app-db.sh` создаёт пользователя приложения и схему `media_content`. Flyway при запуске применяет миграции из `src/main/resources/db/migration`; демонстрационные данные H2 в PostgreSQL не загружаются. Mongock выполняет `CommentMongoMigration` для MongoDB. Контейнеры `app`, `postgres` и `mongo` используют сеть `media-portal`; данные сохраняются в `./postgres-data` и `./mongo-data` (bind mounts). `docker compose down` останавливает контейнеры, не удаляя эти каталоги.

## Локальный демонстрационный запуск: профиль `h2`

Профиль `h2` заменяет PostgreSQL на H2 в памяти и при старте применяет общую миграцию SQL-схемы и `src/main/resources/db/h2/V2__seed_demo_content.sql` со статьями, видео, подкастами и эпизодами. Данные исчезают после остановки процесса. Для запуска **не нужны PostgreSQL и `.env`**, но переменная `MONGODB_URI` должна содержать синтаксически корректную строку подключения: базовая конфигурация создаёт MongoDB-репозиторий даже при отключённом для профиля Mongock.

```bash
MONGODB_URI=mongodb://localhost:27017/media_comments ./gradlew bootRun --args='--spring.profiles.active=h2'
```

Для просмотра и изменения демонстрационного контента достаточно указать URI: без работающей MongoDB приложение стартует, но операции с комментариями не будут доступны. Чтобы проверить и комментарии, запустите MongoDB, доступную по указанному адресу (или измените URI на адрес своей MongoDB). Профиль `h2` задаёт `mongock.enabled=false`, поэтому миграция индексов MongoDB в этом режиме не выполняется; полный запуск с миграциями проверяйте через Compose. Не запускайте одновременно `bootRun` и Compose на одном хостовом порту `8080`.

## Тесты

```bash
./gradlew test
```

Тесты используют JUnit Platform и конфигурацию `src/test/resources/application.properties`: H2 в памяти, отключённый Mongock и тестовый `spring.mongodb.uri`. Есть тесты сервисов, контроллеров, HTTP API, OpenAPI и SQL-миграций. В тестах комментариев MongoDB-репозиторий подменён мок-объектом; `./gradlew test` не проверяет интеграцию с работающим сервером MongoDB и не требует локально запущенных PostgreSQL или MongoDB. Для повторного выполнения без кэша Gradle: `./gradlew test --rerun-tasks`.

## Документация API

После запуска на порту `8080` доступны:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- OpenAPI YAML: http://localhost:8080/v3/api-docs.yaml

Swagger UI встроен в приложение, отдельный контейнер для него не нужен. Примеры запросов также есть в `javaMediaPortal.postman_collection.json`.

## Демонстрационный сценарий комментариев

Комментарии хранятся в MongoDB отдельно от основного контента. Сценарий ниже рассчитан на полный запуск через Compose.

1. Запустите сервисы: `docker compose up --build -d`.
2. Создайте статью через `POST /api/articles` и сохраните её `id`.
3. Создайте комментарий:
   `POST /api/comments?contentType=ARTICLE&contentId=<article-id>` с телом `{ "author": "Читатель", "text": "Спасибо", "metadata": { "source": "demo" } }`.
4. Добавьте ответ:
   `POST /api/comments/<comment-id>/replies` с телом `{ "author": "Редактор", "text": "Рады помочь" }`. Сохраните `id` ответа из результата.
5. Чтобы ответить на этот ответ, используйте **ID ответа** вместо ID корневого комментария:
   `POST /api/comments/<reply-id>/replies` с телом `{ "author": "Читатель", "text": "Спасибо за ответ" }`. В результате `parentId` равен `<reply-id>`; ограничений на глубину вложенности нет. `contentType` и `contentId` наследуются от родителя; их можно указать в запросе, но тогда они должны совпадать с его значениями. Для ответа достаточно существования родительского комментария, даже если исходный контент уже удалён.
6. Получите дерево через `GET /api/comments?contentType=ARTICLE&contentId=<article-id>` — новый комментарий находится в `replies[0].replies[0]` корневого комментария (если других ответов нет). Этот GET по-прежнему требует существования исходного контента.
7. Измените комментарий через `PUT /api/comments/<comment-id>?contentType=ARTICLE&contentId=<article-id>` и удалите ветку через `DELETE` по тому же адресу.

Для `VIDEO`, `PODCAST` и `EPISODE` используется тот же контроллер; меняется только параметр `contentType` и идентификатор `contentId`. Готовые запросы находятся в папке «Комментарии MongoDB» Postman-коллекции.

Проверить индексы (при `MONGO_DATABASE=media_comments`, как в примере) можно командой:

```bash
docker compose exec mongo mongosh media_comments --quiet --eval 'db.comments.getIndexes()'
```

Для проверки схемы и миграций:

```bash
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "\\dt media_content.*"'
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT installed_rank, version, success FROM media_content.flyway_schema_history ORDER BY installed_rank"'
```

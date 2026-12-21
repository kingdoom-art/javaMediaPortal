# javaMediaPortal

Сущьности БД определены в org/example/javamediaportal/entity\
Для генерации геттеров, сеттеров и конструкторов исспользуется библиотека lombok\
Предусмотрено каскадное удаление сущьности подкаста и его эпизодов\
Для тестового запуска предусмотрено наполнение схемы данных данными\

Приложение разделено на несколько слоев:
- Контроллеры - обработка входящих запросов, обертка над сервисным слоем
- Сервисный слой - содержит бизнес логику работы с данными
- Репозиторный - работа непосредственно с сущностями БД

## Запуск и документация API

Для локального запуска с демонстрационной базой H2:

```bash
./gradlew bootRun --args='--spring.profiles.active=h2'
```

После запуска доступны:
- Swagger UI: http://localhost:8080/swagger-ui.html
- Спецификация OpenAPI (JSON): http://localhost:8080/v3/api-docs
- Спецификация OpenAPI (YAML): http://localhost:8080/v3/api-docs.yaml

Проверка тестов: `./gradlew test`.

## Запуск с PostgreSQL через Docker Compose

Необходимо самостоятельно настроить данные для подключения к БД в файле .env, основываясь на существующем файле .env.example, либо установить собственные значения в файл .env.example и на основании него создать .env файл:

```bash
cp .env.example .env
```

Запуск контейнеров:

```bash
docker compose up --build -d
docker compose logs -f app
```

После успешного старта Swagger/OpenAPI будет доступна по следующим адресам, где your_domain ваш домен:

- Swagger UI: http://your_domain/swagger-ui.html
- OpenAPI JSON: http://your_domain/v3/api-docs

Swagger UI встроен в приложение, поэтому отдельный контейнер ему не требуется.\
Контейнеры `app` и `postgres` используют сеть `media-portal`. Данные PostgreSQL сохраняются в папку `./postgres-data`.

При первом создании базы скрипт `docker/postgres/init-app-db.sh` создаёт отдельного пользователя приложения из `APP_DB_USER`/`APP_DB_PASSWORD` и схему `media_content`. Приложение использует эту схему, а Flyway при каждом запуске проверяет и применяет недостающие миграции из `src/main/resources/db/migration`. Демонстрационные данные профиля H2 в PostgreSQL не загружаются.

Для проверки схемы и миграций:

```bash
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "\\dt media_content.*"'
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT installed_rank, version, success FROM media_content.flyway_schema_history ORDER BY installed_rank"'
```

Остановить контейнеры без удаления данных: `docker compose down`.

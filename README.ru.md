<p align="center">
  <a href="README.md">English</a> &middot; <b>Русский</b>
</p>

# spring-ai-demo

Демонстрационный многомодульный проект на **Spring Boot + Spring AI**: модуль `client` принимает вопрос пользователя, отправляет его
LLM-провайдеру (через `ChatClient` с системным промптом и сообщением пользователя), поддерживает вызов инструментов (инструменты
даты/времени
и погоды с tool-search advisor и памятью сессии) и возвращает ответ модели.

## Структура проекта

Gradle-проект из трёх независимых модулей (версии — в `gradle/libs.versions.toml`):

| Модуль   | Описание                                         | Порт |
|----------|--------------------------------------------------|------|
| `client` | Spring AI-приложение (основное API, MCP-клиент) | 8080 |
| `server` | MCP-сервер (инструменты кофейни по MCP)         | 8081 |
| `auth`   | Spring Authorization Server (OAuth2/OIDC)        | 9090 |

## Стек

- Java 25 (Gradle toolchain)
- Spring Boot 4.2.1
- Spring AI 2.1.1 (`spring-ai-starter-model-openai`, tool-search advisor, MCP-сервер/клиент, vector store, session advisor, transformers)
- Gradle (wrapper), Lombok, AspectJ

## Авторизация

Модуль `auth` (порт 9090) — это Spring Authorization Server: он выдаёт токены OAuth2/OIDC и хранит учётные данные пользователей в
PostgreSQL (через JDBC, `JdbcUserDetailsManager`).

В миграции `auth/src/main/resources/db/migration/V0__users.sql` заранее заведены два пользователя:

| Логин    | Пароль |
|----------|--------|
| `admin`  | `pw`   |
| `user`   | `pw`   |

Однако авторизация сейчас **выключена**: конфигурация OAuth2 resource server в модуле `server` и зависимости безопасности в модуле `client`
закомментированы, поэтому все эндпоинты открыты.

## Быстрый старт

1. Создайте локальный файл ключей из шаблона и заполните переменные (дефолтов в конфиге нет — все обязательны):

   ```bash
   cp secret.env.tmp secret.env
   ```

   | Переменная               | Значение                                                                     |
   |--------------------------|------------------------------------------------------------------------------|
   | `OPENAI_API_KEY`         | ключ вашего провайдера (например, OpenRouter)                                |
   | `OPENAI_BASE_URL`        | base URL API-совместимого провайдера (например, `https://openrouter.ai/api`) |
   | `OPENAI_RESPONSES_MODEL` | идентификатор модели провайдера                                                        |
   | `DB_URL`                 | JDBC URL для PostgreSQL модуля `auth` (например, `jdbc:postgresql://localhost:5432/postgres`) |
   | `DB_USERNAME`             | пользователь базы данных для модуля `auth`                                              |
   | `DB_PASSWORD`             | пароль базы данных для модуля `auth`                                                     |

2. Запустите нужные модули:

   ```bash
   ./gradlew :client:bootRun   # 8080
   ./gradlew :server:bootRun   # 8081
   ./gradlew :auth:bootRun     # 9090
   ```

Файл `secret.env` (в корне репозитория) добавлен в `.gitignore` — реальные ключи никогда не коммитятся. Модуль `client` подхватывает его при
старте (`optional:file:secret.env[.properties]`).

## API

### Чат — `POST http://localhost:8080/chat`

Тело запроса:

```json
{
  "prompt": "<системный промпт, необязательно>",
  "question": "<вопрос пользователя, обязателен>"
}
```

Ответ:

```json
{
  "answer": ["<ответ модели>"]
}
```

Пример:

```bash
curl -X POST http://localhost:8080/chat \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Отвечай кратко и по-русски.", "question": "Привет!"}'
```

### Инструменты — `POST http://localhost:8080/tools/date` и `POST /tools/weather`

Тело запроса:

```json
{
  "question": "<вопрос пользователя, обязателен>"
}
```

Ответ:

```json
{
  "answer": ["<ответ модели>"]
}
```

Эндпоинты `/tools/*` дают вызов инструментов: модель сама решает, какие инструменты вызвать (текущие дата и время, прогноз погоды и
предупреждения через NWS API). Tool-search advisor сужает каталог инструментов до релевантных для каждого запроса, а память сессии
сохраняет контекст диалога.

Примеры:

```bash
curl -X POST http://localhost:8080/tools/date \
  -H 'Content-Type: application/json' \
  -d '{"question": "Какое сегодня число?"}'

curl -X POST http://localhost:8080/tools/weather \
  -H 'Content-Type: application/json' \
  -d '{"question": "Какая погода в Лондоне?"}'
```

### MCP — `GET http://localhost:8080/mcp`, `POST /mcp` и `GET /mcp/list`

Эндпоинты `/mcp/*` дают доступ к модели через Model Context Protocol (MCP):

- **`GET /mcp?coffee=<вопрос>`** — отправляет вопрос модели и возвращает ответ в виде обычной текстовой строки.
- **`POST /mcp`** — отправляет вопрос с необязательным системным промптом и возвращает структурированный JSON-ответ.
- **`GET /mcp/list`** — возвращает список доступных MCP-инструментов с их описаниями и схемами входных данных.

Тело запроса для `POST /mcp`:

```json
{
  "prompt": "<системный промпт, необязательно>",
  "question": "<вопрос пользователя, обязателен>"
}
```

Ответ:

```json
{
  "answer": ["<ответ модели>"]
}
```

Примеры:

```bash
# GET с параметром запроса — возвращает обычный текст
curl "http://localhost:8080/mcp?coffee=Как%20тебя%20звать%3F"

# POST с JSON-телом — возвращает структурированный JSON
curl -X POST http://localhost:8080/mcp \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Отвечай кратко.", "question": "Привет!"}'

# Список доступных MCP-инструментов
curl http://localhost:8080/mcp/list
```

## Docker

```bash
docker compose up --build
```

Compose собирает все три модуля (`auth`, `client`, `server`) и запускает их в контейнерах; каждый сервис берёт переменные из локального `secret.env` (через `env_file`).

Модулю `auth` нужен PostgreSQL. Запустите его отдельно с помощью compose-файла в `docker/`:

```bash
docker compose -f docker/docker-compose.yaml up -d
```

Модулю `auth` нужен PostgreSQL. Запустите его отдельно с помощью compose-файла в `docker/`:

```bash
docker compose -f docker/docker-compose.yaml up -d
```

## Тесты

```bash
./gradlew test                     # все модули
./gradlew :client:test             # только юнит-тесты client
```

Тесты не делают сетевых вызовов: юнит-тесты мокают `ChatClient`, интеграционные тесты (`@WebMvcTest`) проверяют эндпоинты контроллеров
с мокированным сервисом. Реальный API-ключ не нужен — достаточно любого непустого значения в `secret.env` (или переменной окружения
`OPENAI_API_KEY`).

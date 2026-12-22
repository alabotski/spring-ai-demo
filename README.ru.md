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

| Модуль   | Описание                              | Порт |
|----------|---------------------------------------|------|
| `client` | Spring AI-приложение (основное API)   | 8080 |
| `server` | Серверное Spring Boot-приложение      | 8081 |
| `auth`   | Spring Boot-приложение аутентификации | 9090 |

## Стек

- Java 25 (Gradle toolchain)
- Spring Boot 4.2.0
- Spring AI 2.1.0 (`spring-ai-starter-model-openai`, tool-search advisor, vector store, session advisor, transformers)
- Gradle (wrapper), Lombok, AspectJ

## Быстрый старт

1. Создайте локальный файл ключей из шаблона и заполните три переменные (дефолтов в конфиге нет — все обязательны):

   ```bash
   cp secret.env.tmp secret.env
   ```

   | Переменная               | Значение                                                                     |
   |--------------------------|------------------------------------------------------------------------------|
   | `OPENAI_API_KEY`         | ключ вашего провайдера (например, OpenRouter)                                |
   | `OPENAI_BASE_URL`        | base URL API-совместимого провайдера (например, `https://openrouter.ai/api`) |
   | `OPENAI_RESPONSES_MODEL` | идентификатор модели провайдера                                              |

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

Пример:

```bash
curl -X POST http://localhost:8080/tools/date \
  -H 'Content-Type: application/json' \
  -d '{"question": "Какое сегодня число?"}'
```

## Docker

```bash
docker compose up --build
```

Compose собирает приложение и запускает его в контейнере; сервис берёт переменные из локального `secret.env` (через `env_file`).

## Тесты

```bash
./gradlew test                     # все модули
./gradlew :client:test             # только юнит-тесты client
./gradlew :client:integrationTest # только интеграционные тесты client
```

Тесты не делают сетевых вызовов: юнит-тесты мокают `ChatClient`, интеграционные тесты (`@WebMvcTest`) проверяют эндпоинты контроллеров
с мокированным сервисом. Реальный API-ключ не нужен — достаточно любого непустого значения в `secret.env` (или переменной окружения
`OPENAI_API_KEY`).

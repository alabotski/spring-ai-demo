<p align="center">
  <a href="README.md">English</a> &middot; <b>Русский</b>
</p>

# spring-ai-demo

Демонстрационный многомодульный проект на **Spring Boot + Spring AI**: модуль `server` принимает вопрос пользователя, отправляет его
LLM-провайдеру (через `ChatClient` с системным промптом и сообщением пользователя) и возвращает ответ модели.

## Структура проекта

Gradle-проект из трёх независимых модулей (версии — в `gradle/libs.versions.toml`):

| Модуль   | Описание                              | Порт |
|----------|---------------------------------------|------|
| `server` | Spring AI-приложение (основное API)   | 8081 |
| `client` | Клиентское Spring Boot-приложение     | 8080 |
| `auth`   | Spring Boot-приложение аутентификации | 9090 |

## Стек

- Java 25 (Gradle toolchain)
- Spring Boot 4.2.0
- Spring AI 2.1.0 (`spring-ai-starter-model-openai`)
- Gradle (wrapper), Lombok

## Быстрый старт

1. Создайте локальный файл ключей из шаблона и заполните три переменные (дефолтов в конфиге нет — все обязательны):

   ```bash
   cp secret.env.tmp secret.env
   ```

   | Переменная          | Значение                                                                     |
   |---------------------|------------------------------------------------------------------------------|
   | `OPENAI_API_KEY`    | ключ вашего провайдера (например, OpenRouter)                                |
   | `OPENAI_BASE_URL`   | base URL API-совместимого провайдера (например, `https://openrouter.ai/api`) |
   | `OPENAI_CHAT_MODEL` | идентификатор модели провайдера                                              |

2. Запустите нужные модули:

   ```bash
   ./gradlew :server:bootRun   # 8081
   ./gradlew :client:bootRun   # 8080
   ./gradlew :auth:bootRun     # 9090
   ```

Файл `secret.env` (в корне репозитория) добавлен в `.gitignore` — реальные ключи никогда не коммитятся. Модуль `server` подхватывает его при
старте (`optional:file:../secret.env`).

## API

### Server — `POST http://localhost:8081/`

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
  "answer": "<ответ модели>"
}
```

Пример:

```bash
curl -X POST http://localhost:8081/ \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Отвечай кратко и по-русски.", "question": "Привет!"}'
```

## Docker

```bash
docker compose up --build
```

Compose собирает и запускает модуль `server` (порт 8081); сервис берёт переменные из локального `secret.env` (через `env_file`).

## Тесты

```bash
./gradlew test          # все модули
./gradlew :server:test  # только server
```

Реальный API-ключ для тестов не нужен: задача `test` модуля `server` подставляет dummy-значение `OPENAI_API_KEY=test-key` (Spring AI
валидирует непустой ключ при старте контекста), сетевых вызовов тесты не делают.

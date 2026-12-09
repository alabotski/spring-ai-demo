# spring-ai-demo

Демонстрационное приложение на **Spring Boot + Spring AI**: принимает вопрос пользователя, отправляет его LLM-провайдеру (через `ChatClient` с системным промптом и сообщением пользователя) и возвращает ответ модели.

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

   | Переменная | Значение |
   |---|---|
   | `OPENAI_API_KEY` | ключ вашего провайдера (например, OpenRouter) |
   | `OPENAI_BASE_URL` | base URL API-совместимого провайдера (например, `https://openrouter.ai/api`) |
   | `OPENAI_CHAT_OPTIONS_MODEL` | идентификатор модели провайдера |

2. Запустите приложение:

   ```bash
   ./gradlew bootRun
   ```

   Приложение доступно на `http://localhost:8080`.

Файл `secret.env` добавлен в `.gitignore` — реальные ключи никогда не коммитятся.

## API

### `POST /`

Тело запроса:

```json
{
  "prompt": "<системный промпт, необязательно>",
  "question": "<вопрос пользователя, обязателно>"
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
curl -X POST http://localhost:8080/ \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Отвечай кратко и по-русски.", "question": "Привет!"}'
```

## Docker

```bash
docker compose up --build
```

Compose-сервис берёт переменные из локального `secret.env` (через `env_file`); приложение будет доступно на порту 8080.

## Тесты

```bash
./gradlew test
```

Реальный API-ключ для тестов не нужен: задача `test` подставляет dummy-значение `OPENAI_API_KEY=test-key` (Spring AI валидирует непустой ключ при старте контекста), сетевых вызовов тесты не делают.
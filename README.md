<p align="center">
  <a href="README.ru.md">Русский</a> &middot; <b>English</b>
</p>

# spring-ai-demo

Demo multi-module project built on **Spring Boot + Spring AI**: the `server` module takes a user question, sends it to an LLM provider (via
`ChatClient` with a system prompt and a user message) and returns the model's answer.

## Project structure

A Gradle project of three independent modules (versions live in `gradle/libs.versions.toml`):

| Module   | Description                            | Port |
|----------|----------------------------------------|------|
| `server` | Spring AI application (main API)       | 8081 |
| `client` | Client Spring Boot application         | 8080 |
| `auth`   | Spring Boot authentication application | 9090 |

## Stack

- Java 25 (Gradle toolchain)
- Spring Boot 4.2.0
- Spring AI 2.1.0 (`spring-ai-starter-model-openai`)
- Gradle (wrapper), Lombok

## Quick start

1. Create a local secrets file from the template and fill in the three variables (there are no defaults in the config — all are required):

   ```bash
   cp secret.env.tmp secret.env
   ```

   | Variable            | Value                                                                      |
   |---------------------|----------------------------------------------------------------------------|
   | `OPENAI_API_KEY`    | your provider's key (e.g. OpenRouter)                                      |
   | `OPENAI_BASE_URL`   | base URL of the API-compatible provider (e.g. `https://openrouter.ai/api`) |
   | `OPENAI_CHAT_MODEL` | provider model identifier                                                  |

2. Start the modules you need:

   ```bash
   ./gradlew :server:bootRun   # 8081
   ./gradlew :client:bootRun   # 8080
   ./gradlew :auth:bootRun     # 9090
   ```

The `secret.env` file (at the repository root) is gitignored — real keys are never committed. The `server` module picks it up at startup
(`optional:file:../secret.env`).

## API

### Server — `POST http://localhost:8081/`

Request body:

```json
{
   "prompt": "<system prompt, optional>",
   "question": "<user question, required>"
}
```

Response:

```json
{
   "answer": "<model answer>"
}
```

Example:

```bash
curl -X POST http://localhost:8081/ \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Answer briefly.", "question": "Hello!"}'
```

## Docker

```bash
docker compose up --build
```

Compose builds and runs the `server` module (port 8081); the service takes its variables from the local `secret.env` (via `env_file`).

## Tests

```bash
./gradlew test          # all modules
./gradlew :server:test  # server only
```

No real API key is needed for tests: the `test` task of the `server` module substitutes a dummy value `OPENAI_API_KEY=test-key` (Spring AI
validates a non-empty key at context startup); the tests make no network calls.

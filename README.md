<p align="center">
  <a href="README.ru.md">Русский</a> &middot; <b>English</b>
</p>

# spring-ai-demo

Demo multi-module project built on **Spring Boot + Spring AI**: the `client` module takes a user question, sends it to an LLM provider (via
`ChatClient` with a system prompt and a user message), supports tool calling (date/time and weather tools with a tool-search advisor and
session memory) and returns the model's answer.

## Project structure

A Gradle project of three independent modules (versions live in `gradle/libs.versions.toml`):

| Module   | Description                                          | Port |
|----------|------------------------------------------------------|------|
| `client` | Spring AI application (main API, MCP client)        | 8080 |
| `server` | MCP server (coffee shop tools over MCP)              | 8081 |
| `auth`   | Spring Authorization Server (OAuth2/OIDC)            | 9090 |

## Stack

- Java 25 (Gradle toolchain)
- Spring Boot 4.2.1
- Spring AI 2.1.1 (`spring-ai-starter-model-openai`, tool-search advisor, MCP server/client, vector store, session advisor, transformers)
- Gradle (wrapper), Lombok, AspectJ

## Authentication

The `auth` module (port 9090) is a Spring Authorization Server: it issues OAuth2/OIDC tokens and stores user credentials in PostgreSQL
(via JDBC, `JdbcUserDetailsManager`).

Two users are pre-configured in the migration `auth/src/main/resources/db/migration/V0__users.sql`:

| Username | Password |
|----------|----------|
| `admin`  | `pw`     |
| `user`   | `pw`     |

However, authentication is currently **disabled**: the OAuth2 resource server configuration in the `server` module and the security
dependencies in the `client` module are commented out, so all endpoints are open.

## Quick start

1. Create a local secrets file from the template and fill in the variables (there are no defaults in the config — all are required):

   ```bash
   cp secret.env.tmp secret.env
   ```

   | Variable                 | Value                                                                             |
   |--------------------------|-----------------------------------------------------------------------------------|
   | `OPENAI_API_KEY`         | your provider's key (e.g. OpenRouter)                                              |
   | `OPENAI_BASE_URL`        | base URL of the API-compatible provider (e.g. `https://openrouter.ai/api`)       |
   | `OPENAI_RESPONSES_MODEL` | provider model identifier                                                         |
   | `DB_URL`                 | JDBC URL for the `auth` module's PostgreSQL (e.g. `jdbc:postgresql://localhost:5432/postgres`) |
   | `DB_USERNAME`             | database user for the `auth` module                                               |
   | `DB_PASSWORD`             | database password for the `auth` module                                            |

2. Start the modules you need:

   ```bash
   ./gradlew :client:bootRun   # 8080
   ./gradlew :server:bootRun   # 8081
   ./gradlew :auth:bootRun     # 9090
   ```

The `secret.env` file (at the repository root) is gitignored — real keys are never committed. The `client` module picks it up at startup
(`optional:file:secret.env[.properties]`).

## API

### Chat — `POST http://localhost:8080/chat`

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
   "answer": ["<model answer>"]
}
```

Example:

```bash
curl -X POST http://localhost:8080/chat \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Answer briefly.", "question": "Hello!"}'
```

### Tools — `POST http://localhost:8080/tools/date` and `POST /tools/weather`

Request body:

```json
{
   "question": "<user question, required>"
}
```

Response:

```json
{
   "answer": ["<model answer>"]
}
```

The `/tools/*` endpoints expose tool calling: the model decides which tools to invoke on its own (current date and time, weather forecast
and alerts via the NWS API). A tool-search advisor narrows the tool catalog to the tools relevant to each request, and session memory
keeps the conversation context.

Examples:

```bash
curl -X POST http://localhost:8080/tools/date \
  -H 'Content-Type: application/json' \
  -d '{"question": "What day is it today?"}'

curl -X POST http://localhost:8080/tools/weather \
  -H 'Content-Type: application/json' \
  -d '{"question": "What is the weather in London?"}'
```

### MCP — `GET http://localhost:8080/mcp`, `POST /mcp` and `GET /mcp/list`

The `/mcp/*` endpoints expose the model via the Model Context Protocol (MCP):

- **`GET /mcp?coffee=<question>`** — sends a question to the model and returns the answer as a plain text string.
- **`POST /mcp`** — sends a question with an optional system prompt and returns a structured JSON response.
- **`GET /mcp/list`** — returns a list of available MCP tools with their descriptions and input schemas.

Request body for `POST /mcp`:

```json
{
  "prompt": "<system prompt, optional>",
  "question": "<user question, required>"
}
```

Response:

```json
{
  "answer": ["<model answer>"]
}
```

Examples:

```bash
# GET with query parameter — returns plain text
curl "http://localhost:8080/mcp?coffee=What%20is%20your%20name%3F"

# POST with JSON body — returns structured JSON
curl -X POST http://localhost:8080/mcp \
  -H 'Content-Type: application/json' \
  -d '{"prompt": "Answer briefly.", "question": "Hello!"}'

# List available MCP tools
curl http://localhost:8080/mcp/list
```

## Docker

```bash
docker compose up --build
```

Compose builds all three modules (`auth`, `client`, `server`) and runs them in containers; each service takes its variables from the local `secret.env` (via `env_file`).

The `auth` module needs PostgreSQL. Start it separately with the compose file in `docker/`:

```bash
docker compose -f docker/docker-compose.yaml up -d
```

The `auth` module needs PostgreSQL. Start it separately with the compose file in `docker/`:

```bash
docker compose -f docker/docker-compose.yaml up -d
```

## Tests

```bash
./gradlew test                     # all modules
./gradlew :client:test             # client unit tests only
```

The tests make no network calls: unit tests mock `ChatClient`, and integration tests (`@WebMvcTest`) hit the controller endpoints with a
mocked service. No real API key is needed — any non-empty value in `secret.env` (or the `OPENAI_API_KEY` environment variable) is enough.

# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project language: English

The project is kept in English: all code, comments, documentation, commit messages and instruction files are written in English. The only
exception is `README.ru.md`, which is deliberately Russian (see "README: two versions are mandatory" below).

## Stack

Java 25 (Gradle toolchain), Spring Boot 4.2.1, Spring AI 2.1.1 (`spring-ai-starter-model-openai`, tool-search advisor, MCP server/client,
vector store, session advisor, transformers), Gradle (wrapper), Lombok (`@Slf4j`, `@RequiredArgsConstructor`, constructor injection), AspectJ.
Request/response DTOs are records. Indentation — 2 spaces.

## Structure: multi-module Gradle project with three independent modules

- `client` — Spring AI application (port 8080), package `by.spring.ai.client`.
- `server` — standalone Spring Boot application (port 8081), package `by.spring.ai.server`.
- `auth` — standalone Spring Boot application (port 9090), package `by.spring.ai.auth`.

The root `settings.gradle.kts` declares the modules; there is no root `build.gradle.kts` — every module configures itself and takes versions
from `gradle/libs.versions.toml`. Build logic lives in `buildSrc` (convention plugin `java-conventions`).

## Commands

- Build all modules: `./gradlew build`; single module: `./gradlew :client:build`
- Tests: `./gradlew test` (all modules); single module: `./gradlew :client:test`;
  single test: `./gradlew :client:test --tests "by.spring.ai.client.service.ChatServiceTest"`
- Run locally: `cp secret.env.tmp secret.env`, fill in the variables, then `./gradlew :client:bootRun` (port 8080); server —
  `./gradlew :server:bootRun` (8081), auth — `./gradlew :auth:bootRun` (9090)
- Docker: `docker compose up --build` (builds all three modules and runs them in containers, takes `secret.env` via `env_file`)

## Configuration is via secret.env, no defaults

The concrete provider, model and database are not hardcoded — they are set via environment variables from `secret.env` (imported in
`client/src/main/resources/application.yaml` as `optional:file:secret.env[.properties]`; template — `secret.env.tmp`). There are no
defaults, all variables are required:

- `OPENAI_API_KEY` — provider key (e.g. an OpenRouter key)
- `OPENAI_BASE_URL` — base URL of the API-compatible provider (e.g. `https://openrouter.ai/api`)
- `OPENAI_RESPONSES_MODEL` — provider model identifier
- `DB_URL` — JDBC URL for the `auth` module's PostgreSQL
- `DB_USERNAME` — database user for the `auth` module
- `DB_PASSWORD` — database password for the `auth` module

## API

Client (port 8080):

- `POST /chat`: body `{"prompt": "<system prompt>", "question": "<user question>"}` → `{"answer": ["..."]}`. `question` is `@NotNull`;
  `prompt` is optional.
- `POST /tools/date`, `POST /tools/weather`: body `{"question": "<user question>"}` → `{"answer": ["..."]}`. `question` is `@NotNull`.
  Tool calling: the model decides which tools to invoke (date/time, weather via NWS API).
- `GET /mcp?coffee=<question>`: returns the model's answer as a plain text string.
- `POST /mcp`: body `{"prompt": "<system prompt, optional>", "question": "<user question>"}` → `{"answer": ["..."]}`. `question` is
  `@NotNull`; `prompt` is optional.
- `GET /mcp/list`: returns a list of available MCP tools with their descriptions and input schemas.

## Code

**Mandatory rules for code:**

1. **Use lombok whenever possible**.
2. **Use `var` whenever possible** — prefer type inference with `var` over explicit type declarations.

## Tests

**Mandatory rules for tests:**

1. **Use AssertJ for all assertions** — never use JUnit's `assertEquals`, `assertTrue`, etc. Always use AssertJ's `assertThat` and its
   fluent API.
2. **Write tests for every code change** — any change to the code must be accompanied by corresponding tests.

Run `./gradlew clean test` after changes to ensure all tests pass.

Tests make no network calls: unit tests mock `ChatClient`, integration tests (`@WebMvcTest`) check controller endpoints with a mocked
service. No real API key is needed — any non-empty value in `secret.env` (or the `OPENAI_API_KEY` environment variable) is enough.

## Secrets

`secret.env` is gitignored and never committed; `secret.env.tmp` is a git-tracked template with empty variable values. Never write real API
keys into files in the repository.

## README: two versions are mandatory

`README.md` is the English version, `README.ru.md` is the Russian version. Mandatory rule: a change to one file must be applied to the other
file in the corresponding language (content in sync). Each file has a language switcher in its header: a link to the other file and the
current language in bold (`<a href="README.ru.md">Русский</a> &middot; <b>English</b>`); this rule and switcher extend to any new readme
files.

## Commits

Short, imperative, no prefixes (e.g.: `Add support prompt & question`).

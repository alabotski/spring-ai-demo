# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project language: English

The project is kept in English: all code, comments, documentation, commit messages and instruction files are written in English. The only
exception is `README.ru.md`, which is deliberately Russian (see "README: two versions are mandatory" below).

## Stack

Java 25 (Gradle toolchain), Spring Boot 4.2.0, Spring AI 2.1.0 (`spring-ai-starter-model-openai`), Gradle (wrapper), Lombok (`@Value`,
`@Builder`, `@RequiredArgsConstructor`, constructor injection). Indentation — 2 spaces.

## Structure: multi-module Gradle project with three independent modules

- `server` — Spring AI application (port 8081), package `by.spring.ai`.
- `client` — standalone Spring Boot application (port 8080), package `by.spring.ai.client`.
- `auth` — standalone Spring Boot application (port 9090), package `by.spring.ai.auth`.

The root `settings.gradle.kts` configures `pluginManagement` and `dependencyResolutionManagement` (`FAIL_ON_PROJECT_REPOS`) and declares the
modules; there is no root `build.gradle.kts` — every module configures itself and takes versions from `gradle/libs.versions.toml`. Modules
must not declare `repositories { }`.

## Commands

- Build all modules: `./gradlew build`; single module: `./gradlew :server:build`
- Tests: `./gradlew test` (all modules); single module: `./gradlew :server:test`; single test:
  `./gradlew :server:test --tests "by.spring.ai.service.SpringAiServiceTest"`
- Run locally: `cp secret.env.tmp secret.env`, fill in the variables, then `./gradlew :server:bootRun` (port 8081); client —
  `./gradlew :client:bootRun` (8080), auth — `./gradlew :auth:bootRun` (9090)
- Docker: `docker compose up --build` (builds and runs server, port 8081, takes `secret.env` via `env_file`)

## Provider is configured via secret.env, no defaults

The concrete provider and model are not hardcoded — they are set via environment variables from `secret.env` (imported in
`server/src/main/resources/application.yaml` as `optional:file:../secret.env[.properties]`; template — `secret.env.tmp`). All three are
required, there are no defaults:

- `OPENAI_API_KEY` — provider key (e.g. an OpenRouter key)
- `OPENAI_BASE_URL` — base URL of the API-compatible provider (e.g. `https://openrouter.ai/api`)
- `OPENAI_CHAT_MODEL` — provider model identifier

## API

Server (port 8081): `POST /` (root): body `{"prompt": "<system prompt>", "question": "<user question>"}` → `{"answer": "..."}`. `question`
is `@NotNull`; `prompt` is optional.

## Tests

Write and update tests for new code; run `./gradlew test` after changes.

The `server` module's `test` task substitutes a dummy key `OPENAI_API_KEY=test-key` (Spring AI validates a non-empty key at context startup;
tests do not need a real key and make no network calls).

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

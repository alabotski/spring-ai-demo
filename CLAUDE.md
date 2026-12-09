# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Стек

Java 25 (Gradle toolchain), Spring Boot 4.2.0, Spring AI 2.1.0 (`spring-ai-starter-model-openai`), Gradle (wrapper), Lombok (`@Value`, `@Builder`, `@RequiredArgsConstructor`, конструкторные инъекции). Отступ — 2 пробела.

## Команды

- Сборка: `./gradlew build`
- Тесты: `./gradlew test`; один тест: `./gradlew test --tests "by.spring.ai.service.SpringAiServiceTest"`
- Локальный запуск: `cp secret.env.tmp secret.env`, заполнить переменные, затем `./gradlew bootRun` (порт 8080)
- Docker: `docker compose up --build` (порт 8080, берёт `secret.env` через `env_file`)

## Провайдер настраивается через secret.env, дефолтов нет

Конкретный провайдер и модель не зашиты в код — задаются переменными окружения из `secret.env` (см. `src/main/resources/application.yaml`; шаблон — `secret.env.tmp`). Все три обязательны, значений по умолчанию нет:

- `OPENAI_API_KEY` — ключ провайдера (например, ключ OpenRouter)
- `OPENAI_BASE_URL` — base URL API-совместимого провайдера (например, `https://openrouter.ai/api`)
- `OPENAI_CHAT_OPTIONS_MODEL` — идентификатор модели провайдера

## API

`POST /` (корень): тело `{"prompt": "<системный промпт>", "question": "<вопрос пользователя>"}` → `{"answer": "..."}`. `question` — `@NotNull`; `prompt` необязателен.

## Тесты

Писать и обновлять тесты для нового кода; после изменений запускать `./gradlew test`.

Задача `test` подставляет dummy-ключ `OPENAI_API_KEY=test-key` (Spring AI валидирует непустой ключ при старте контекста; реальный ключ тестам не нужен, сетевых вызовов они не делают).

## Секреты

`secret.env` игнорируется git и не коммитится; `secret.env.tmp` — отслеживаемый git шаблон с пустыми значениями переменных. Никогда не записывать реальные API-ключи в файлы репозитория.

## Коммиты

Краткие, императив, без префиксов (например: `Add support prompt & question`).
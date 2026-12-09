---
name: ask-ai
description: Send a question to the local spring-ai-demo application (POST /) and show the model answer. Invoked by the user as /ask-ai <question>.
disable-model-invocation: true
---

# /ask-ai

Sends a question to the spring-ai-demo application and shows the model answer.
Argument: `$ARGUMENTS` — the user's question. If the argument is empty — ask the user for the question and stop.

## Steps

1. **Check the config.** Read `secret.env` in the project root. All three variables are required (there are no defaults in
   `application.yaml`): `OPENAI_API_KEY` (provider key, e.g. OpenRouter), `OPENAI_BASE_URL`, `OPENAI_CHAT_MODEL`. If the file is missing or
   any value is empty — warn the user (template: `cp secret.env.tmp secret.env`), ask them to fill in `secret.env` manually and stop (never
   write the key yourself).

2. **Check that the application is running:**

   ```bash
   curl -s -o /dev/null -m 2 -w '%{http_code}' http://localhost:8081/ || true
   ```

   Any HTTP code (including 405) means the application responds. If the connection is refused (code `000`) — go to step 3.

3. **Start the application in the background** (Bash command with `run_in_background: true`):

   ```bash
   ./gradlew :server:bootRun
   ```

   Wait for it to come up by polling the port (up to ~90 seconds, Gradle may build the project):

   ```bash
   for i in $(seq 1 45); do
     code=$(curl -s -o /dev/null -m 2 -w '%{http_code}' http://localhost:8081/ || true)
     [ "$code" != "000" ] && echo "UP ($code)" && break
     sleep 2
   done
   ```

   If it does not come up — show the user the tail of the background task output and stop.

4. **Send the question** (the question is passed via `jq --arg` to safely escape quotes and special characters):

   ```bash
   jq -n --arg q "$ARGUMENTS" '{prompt: "Answer briefly.", question: $q}' \
     | curl -s -X POST http://localhost:8081/ -H 'Content-Type: application/json' -d @-
   ```

5. **Show the user** the `answer` field from the response (in full, without extra formatting). If an error is returned — show it and explain
   the likely cause (invalid key, provider limits or unavailability, model timeout).

6. **Tell** the user that the application is still running in the background (if it was started by this skill), and that it can be stopped
   on request (`pkill -f bootRun`). Do not kill the process yourself without being asked.

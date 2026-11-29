---
description: Log format, Map argument, S5145 and what never to log
paths:
  - "src/main/java/**/*.java"
---

# Logs

- **EVT-146** Logs follow `ClassName.method - message`.
- **EVT-147** The message is literal text; data goes in a single `Map` argument (`logger.error("X.y - Failed to create the user {}", Map.of("person_key", key), e)`), never interpolated in the sentence.
- **EVT-148** The exception is passed as the last argument, never `e.getMessage()`, except where a gateway rule forbids passing it because its message embeds a body or a URL.
- **EVT-149** A log never receives a value that came straight from the request (path variable, query string, body), which Sonar flags as log injection (`javasecurity:S5145`) and fails the quality gate.
- **EVT-150** Log the value of the loaded entity (`event.getEventKey()`) instead, or leave it out when nothing was loaded yet.
- **EVT-151** In the application layer, every `if` that changes the flow has a log as its first line: `logger.warn` when it refuses the request, `logger.info` when it takes another path.
- **EVT-152** Passwords and tokens never appear in a log or a response, and the log `Map` never includes them.
- **EVT-153** Logs never receive a DTO, schema, response or entity: only the single `Map` with the chosen fields; records do not override `toString`.
- **EVT-154** Documents (CPF, CNPJ) and keys may be logged.

---
tags:
  - claude
  - claude-api
  - api-access
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - structured-data
---

# Structured data with prefill and stop sequences

## What it is for

Getting raw JSON (or code, CSV, lists) with no markdown fence and no commentary, so a user can copy it or your code can parse it.

## Key concepts

- Asked for JSON, Claude tends to wrap it in a ```` ```json ```` block and add an explanation. The JSON is right but the wrapping gets in the way. The course example is an AWS EventBridge rule generator.
- Assistant prefill means ending the messages list with an assistant message whose text Claude must continue. Prefilling ```` ```json ```` makes Claude behave as if it has already opened the code block.
- A stop sequence is a string that ends generation as soon as Claude produces it. With ```` ``` ```` as the stop sequence, generation stops when Claude tries to close the block.
- Combined, Claude writes only the JSON body. You then `strip()` stray newlines and parse with `json.loads`.
- The technique works for any structured output (Python snippets, bulleted lists, CSV). Find what Claude naturally wraps the content in and use that as prefill and stop sequence.
- As the example shows, the returned text starts after the prefill, which is why it parses directly as JSON.

## Code (Python SDK)

```python
import json

def chat(messages, system=None, temperature=1.0, stop_sequences=[]):
    params = {"model": model, "max_tokens": 1000, "messages": messages, "temperature": temperature}
    if system:
        params["system"] = system
    if stop_sequences:
        params["stop_sequences"] = stop_sequences
    return client.messages.create(**params).content[0].text

messages = []
add_user_message(messages, "Generate a very short event bridge rule as json")
add_assistant_message(messages, "```json")
text = chat(messages, stop_sequences=["```"])
rule = json.loads(text.strip())
```

## Course vs current API (November 2026)

- Assistant prefill returns a 400 error on Claude 4.6 and later models. The lesson itself says so and points to structured outputs.
- Current way to get JSON is structured outputs, with `output_config: {format: {...}}` (a JSON schema) or `client.messages.parse()`. Tool definitions take `strict: true` for schema-exact tool inputs.
- The older `output_format` parameter is deprecated.
- Stop sequences still exist, but you no longer need them to strip a code fence when the format is enforced.

## Pitfalls

- Forgetting `strip()` before `json.loads`, which can fail on leading or trailing newlines.
- Using the technique on a current model, where the prefill request is rejected.
- The course does not cover output that stops early (max tokens) or JSON containing a triple backtick. Both would break the parse (my observation, not the course's).

## See also

[[messages-and-conversations]], [[eval-grading]], [[prompt-evaluation-workflow]], [[course-vs-current-api]]

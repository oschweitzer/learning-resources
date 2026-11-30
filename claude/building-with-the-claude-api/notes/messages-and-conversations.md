---
tags:
  - claude
  - claude-api
  - api-access
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - multi-turn-conversations
---

# Messages and multi-turn conversations

## What it is for

Building a chat that remembers earlier turns. The API keeps nothing between calls, so your code has to carry the history.

## Key concepts

- Claude and the API are stateless. Each request stands alone and Claude has no memory of earlier exchanges.
- Without history, a follow-up such as "Write another sentence" has no context and Claude may write about something unrelated.
- A conversation needs two things from your code. You keep a list of every message, and you send the whole list with every request.
- The flow has four steps. Send the first user message, append Claude's reply as an assistant message, append the follow-up as a user message, then send the full list again.
- The course wraps this in three helpers, `add_user_message`, `add_assistant_message` and `chat`. They are reused for the rest of the course.

## Code (Python SDK)

```python
def add_user_message(messages, text):
    messages.append({"role": "user", "content": text})

def add_assistant_message(messages, text):
    messages.append({"role": "assistant", "content": text})

def chat(messages):
    message = client.messages.create(model=model, max_tokens=1000, messages=messages)
    return message.content[0].text

messages = []
add_user_message(messages, "Define quantum computing in one sentence")
answer = chat(messages)
add_assistant_message(messages, answer)
add_user_message(messages, "Write another sentence")
final_answer = chat(messages)
```

## Pitfalls

- Sending only the latest user message loses all context.
- Forgetting to append Claude's own reply as an `assistant` message before the next user turn.
- `chat` returns `content[0].text`, which assumes the first content block is text.
- The history grows with each turn, so every request sends (and bills) more input tokens. The course does not discuss this, it is my own inference.

## See also

[[api-request-lifecycle]], [[system-prompts-and-temperature]], [[prefill-and-stop-sequences]]

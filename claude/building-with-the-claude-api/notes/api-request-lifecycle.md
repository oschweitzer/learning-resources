---
tags:
  - claude
  - claude-api
  - api-access
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - accessing-the-api
  - getting-an-api-key
  - making-a-request
---

# API request lifecycle

## What it is for

Knowing the path of a request (client, your server, Anthropic API, Claude, back again) helps you protect the API key, pick sensible token limits, handle each stop reason and find where a bug sits.

## Key concepts

- A request goes through five steps. The client app calls your server, your server calls the Anthropic API, Claude processes the text, the response comes back to your server, and your server forwards it to the client.
- Never call the Anthropic API from client-side code. The secret key would ship with the app and anyone could extract it, so a server holds the key and calls Anthropic for the app.
- Your server can use an official SDK (Python, TypeScript, JavaScript, Go, Ruby) or plain HTTP.
- Every request carries four things. The API key identifies you, the model name picks the model, the messages list holds the input, and max tokens caps the length of the output.
- Inside Claude, the text goes through tokenisation (words, parts of words, spaces, symbols), embedding (each token becomes a list of numbers standing for its possible meanings), contextualisation (neighbouring tokens refine each embedding) and generation.
- Generation is a loop. The output layer gives a probability to each possible next token, Claude samples one (not always the most likely), appends it and repeats.
- After each token Claude checks three stop conditions. It stops when max tokens is reached, when it emits an end-of-sequence token, or when it produces a stop sequence you defined.
- The response returns the generated message, a usage block with input and output token counts, and a stop reason that says why generation ended.
- API use is billed separately from a Claude subscription. The Console (platform.claude.com) may ask for credit even if you pay for Claude. Max, Ultra and Team plans include monthly API credits that you claim by linking a Console organisation.
- You can create a key without credit, but requests fail until you add some.
- When creating the course key, scope it to the Default workspace. An organisation-wide key needs an extra header that the course code does not send.
- The Console shows the full key only once. If you lose it, create a new one.
- The course stores the key in a `.env` file as `ANTHROPIC_API_KEY`, loads it with `python-dotenv`, and adds `.env` to `.gitignore` so the key never reaches version control.
- `max_tokens` is a ceiling, not a target. Claude stops when it hits the limit but does not try to reach it.
- Each message is a dict with a `role` (`user` for human input, `assistant` for Claude's output) and a `content`.
- The text of the reply lives in `message.content[0].text`. The rest of the response object is metadata.

## Code (Python SDK)

```python
# %pip install "anthropic<1" python-dotenv
from dotenv import load_dotenv
load_dotenv()  # reads ANTHROPIC_API_KEY from .env

from anthropic import Anthropic

client = Anthropic()
model = "claude-haiku-4-5"

message = client.messages.create(
    model=model,
    max_tokens=1000,
    messages=[{"role": "user", "content": "What is quantum computing? Answer in one sentence"}],
)
print(message.content[0].text)
```

## Numbers and limits

- Four required inputs per request (key, model, messages, max tokens).
- Three stop conditions (max tokens, end-of-sequence, stop sequence).
- The course examples use `max_tokens=1000`.
- Suggested key expiry for the course is 30 days.
- The course pins `anthropic<1` and Claude Haiku 4.5. Newer package versions break the code from the Temperature lesson onwards.

## Course vs current API (November 2026)

- The course runs on `claude-haiku-4-5` with `anthropic<1`. Current models are `claude-opus-5-5` (default, $4/$20 per MTok), `claude-sonnet-5-5` ($2/$10), `claude-haiku-5-5` ($0.10/$0.50) and `claude-fable-5-2` (most capable), all with a 1M token context.
- Credentials still come from the `ANTHROPIC_API_KEY` environment variable. You can also log in with the Anthropic CLI (`ant auth login`).
- The lesson itself warns that Claude Sonnet 4 is retired and requests to it fail.

## Pitfalls

- Putting the API key in a mobile or browser app exposes it to anyone.
- Treating `max_tokens` as a target length. It only truncates.
- Forgetting that a subscription does not pay for API calls.
- Losing the key after the creation dialog closes. It cannot be shown again.
- Upgrading the SDK mid-course breaks later lessons (temperature, prefill).

## See also

[[messages-and-conversations]], [[system-prompts-and-temperature]], [[response-streaming]], [[streaming-vs-standard-responses]], [[course-vs-current-api]]

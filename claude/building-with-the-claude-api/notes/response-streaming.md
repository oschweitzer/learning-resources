---
tags:
  - claude
  - claude-api
  - api-access
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - response-streaming
---

# Response streaming

## What it is for

Showing text to the user as Claude writes it, instead of a spinner during a long wait.

## Key concepts

- A standard call makes your server wait for the whole reply before sending anything to the client. Users see only a loading indicator.
- With streaming, Claude first sends an initial response confirming it has started, then the text arrives as a series of small events. Your server forwards each chunk, so the answer builds up word by word. All events belong to one request.
- Events arrive in this order. `MessageStart` opens the message, `ContentBlockStart` opens a block (text or tool use), `ContentBlockDelta` carries a chunk of text (repeated), `ContentBlockStop` closes the block, `MessageDelta` signals the message is complete, and `MessageStop` ends the message information.
- The text you display lives in the `ContentBlockDelta` events.
- `stream=True` on `messages.create` gives you raw events (printed as objects such as `RawMessageStartEvent`).
- The SDK helper `client.messages.stream(...)` with `stream.text_stream` yields only the text, which is usually all you need.
- After the loop, `stream.get_final_message()` returns the complete assembled message, for example to store it in a database.

## Code (Python SDK)

```python
# Raw events
stream = client.messages.create(model=model, max_tokens=1000, messages=messages, stream=True)
for event in stream:
    print(event)

# Text only, then the full message
with client.messages.stream(model=model, max_tokens=1000, messages=messages) as stream:
    for text in stream.text_stream:
        print(text, end="")  # or send the chunk to the client
    final_message = stream.get_final_message()
```

## Numbers and limits

- The course says a response can take 10 to 30 seconds to generate.
- Six event types.

## Course vs current API (November 2026)

- Streaming is now the recommended approach for long outputs and large `max_tokens` values, not only for user experience.
- `stream.get_final_message()` is still the SDK helper to get the full message once streaming ends.

## Pitfalls

- Parsing every raw event by hand when `text_stream` is enough.
- Forgetting to collect the final message when you need to store or post-process the reply.
- Reading text from `ContentBlockStart` or `MessageDelta`. The text is in the deltas of the content block.

## See also

[[streaming-vs-standard-responses]], [[api-request-lifecycle]], [[messages-and-conversations]]

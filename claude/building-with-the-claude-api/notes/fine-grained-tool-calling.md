---
tags:
  - claude
  - claude-api
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - fine-grained-tool-calling
---

# Fine-grained tool calling

## What it is for

Streaming tool arguments as fast as Claude generates them. Useful when users should see progress while a large tool input is being written, or when you want to start working on partial arguments early.

## Key concepts

- With streaming on, text arrives as content block delta events. Tool arguments arrive as `InputJsonEvent` (chunk type `input_json`).
- Each `InputJsonEvent` has `partial_json` (the new chunk) and `snapshot` (all JSON received so far).
- By default the API buffers argument chunks and validates them. It waits for a complete top-level key-value pair, checks it against the schema, then sends the buffered chunks at once.
- That buffering is why default tool streaming shows pauses followed by bursts.
- Fine-grained tool calling turns off that API-side validation. Chunks arrive as soon as they are generated, with no wait between top-level keys.
- It is enabled per tool with `"eager_input_streaming": True` in the tool definition.
- The cost is that invalid JSON can reach you (the course shows `"word_count": undefined`). Your code must handle parse errors.
- Without fine-grained mode, the API's validation may wrap a problem value in a string, which may not match your schema either.
- Use it for real-time progress, early processing of partial results, or when buffering hurts the user experience, and only if you can handle broken JSON. The default is fine for most applications.

## Code (Python SDK)

```python
run_conversation(
    messages,
    tools=[{**save_article_schema, "eager_input_streaming": True}],
)

for chunk in stream:
    if chunk.type == "input_json":
        print(chunk.partial_json)
        try:
            args = json.loads(chunk.snapshot)
        except json.JSONDecodeError:
            print("Received invalid JSON, continuing...")
```

## Course vs current API (November 2026)

- Fine-grained tool streaming is generally available. Set `eager_input_streaming: true` on the tool and use the regular `client.messages.stream(...)`. No beta header is needed, and the old `fine-grained-tool-streaming-2025-05-14` header is legacy.
- The accumulated partial JSON can still be invalid, so validate the final input before running the tool.

## Pitfalls

- Calling `json.loads` on a snapshot without a `try` block.
- Running the tool on arguments that were never validated.
- Turning it on everywhere when the default buffered stream would be good enough.

## See also

[[tool-use-loop]], [[default-vs-fine-grained-tool-streaming]]

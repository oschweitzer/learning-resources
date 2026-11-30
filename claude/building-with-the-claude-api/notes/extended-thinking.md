---
tags:
  - claude
  - claude-api
  - features
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - extended-thinking
---

# Extended thinking

## What it is for

Extended thinking gives Claude a reasoning step (its "scratch paper") before the final answer. It raises accuracy on hard problems and shows the reasoning that led to the answer.

## Key concepts

- With thinking on, the assistant message holds a thinking block followed by a text block, instead of a single text block.
- Benefits listed by the course are better reasoning on complex tasks, higher accuracy on hard problems and visibility into the thought process.
- Trade-offs are higher cost (thinking tokens are billed), higher latency and more complex response handling.
- Use it last. Run the prompt without thinking first, optimise the prompt, and only turn thinking on if accuracy still falls short.
- Each thinking block carries a signature, a cryptographic token proving the thinking text was not modified. It stops developers from editing Claude's reasoning to steer it somewhere unsafe.
- A thinking block can come back redacted when internal safety systems flag it. The content stays encrypted, so you can send the full message back in later turns without losing context.
- A special trigger string forces a redacted block, so you can test that your app handles one without crashing. The course does not give the string.
- Thinking is not compatible with some features, message prefilling most notably, and it restricts temperature.

## Code (Python SDK)

The course adds `thinking` and `thinking_budget` arguments to its `chat` helper.

```python
def chat(messages, system=None, temperature=1.0, stop_sequences=[],
         tools=None, thinking=False, thinking_budget=1024):
    params = {...}
    if thinking:
        params["max_tokens"] = thinking_budget + 1000
        params["thinking"] = {
            "type": "enabled",
            "budget_tokens": thinking_budget,
        }
    ...

chat(messages, thinking=True)
```

## Numbers and limits

- Minimum `budget_tokens` is 1024.
- `max_tokens` must be greater than `budget_tokens` (the course sets budget + 1000).

## Course vs current API (November 2026)

The lesson page itself warns that Claude 4.7 and later reject `budget_tokens`. Current state of the API:

- On Claude 4.6+ models use `thinking: {"type": "adaptive"}` and set depth with `output_config: {"effort": "low" | "medium" | "high" | "xhigh" | "max"}`.
- `budget_tokens` is deprecated on Opus and Sonnet 4.6 and rejected with a 400 on the newest models (Opus 5.5, Sonnet 5.5, Fable).
- On Opus 5.5 thinking cannot be turned off.
- Raw chain of thought is never returned. Recent models default to an omitted thinking display. `display: "summarized"` returns a summary.
- Pass thinking blocks back unchanged in later turns, as the course already says for signed and redacted blocks.

## Pitfalls

- Reaching for thinking before fixing the prompt. It adds cost and latency.
- Setting `max_tokens` at or below the thinking budget.
- Code that only reads `content[0].text` breaks, because the first block is now a thinking block.
- Editing or dropping thinking blocks before sending them back. The signature check fails.
- Combining thinking with prefilling.

## See also

[[prompt-caching]], [[course-vs-current-api]]

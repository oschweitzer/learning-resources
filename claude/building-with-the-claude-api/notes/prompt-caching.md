---
tags:
  - claude
  - claude-api
  - features
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - prompt-caching
  - rules-of-prompt-caching
  - prompt-caching-in-action
---

# Prompt caching

## What it is for

Prompt caching keeps the processing work done on the start of a request so that later requests sending the same content reuse it. Repeat requests run faster and the cached part costs less. It only helps when identical content is sent again and again.

## Key concepts

- Without caching, Claude throws away its input processing (tokenising, embedding, adding context) after each reply. With caching, the first request writes that work to a cache and later requests read it back.
- Good fits are document analysis (many questions about one large document), iterative editing on a fixed base, large system prompts, complex tool schemas and repeated message content.
- Caching is off by default. You add a cache breakpoint to a block with `"cache_control": {"type": "ephemeral"}`.
- Everything up to and including the breakpoint is cached. Content after it is processed normally.
- The match must be exact. Adding the word "please", or changing one character, before the breakpoint invalidates the cache.
- The shorthand message form (a plain string) has no room for `cache_control`, so you use the longhand form with text blocks. A string system prompt becomes a list with one text block that carries the field.
- To cache tools, put `cache_control` on the last tool in the list. The course copies the list and that tool first so the original definitions stay untouched.
- Breakpoints can go on system prompts, tool definitions, image blocks, and tool use and tool result blocks. A breakpoint on a later message caches all earlier user and assistant turns too.
- Claude processes a request in a fixed order, tools then system prompt then messages. If the system prompt changes but the tools do not, you get a cache read for the tools and a cache write for the new system prompt.
- The course suggests a breakpoint after the tools and another partway through the conversation history, so a change in one part does not invalidate everything.
- The response `usage` shows what happened. `cache_creation_input_tokens` counts tokens written, `cache_read_input_tokens` counts tokens read back.

## Code (Python SDK)

```python
# Cache the tool schemas: mark the last tool, on a copy
tools_clone = tools.copy()
last_tool = tools_clone[-1].copy()
last_tool["cache_control"] = {"type": "ephemeral"}
tools_clone[-1] = last_tool

# Cache the system prompt: longhand list of text blocks
system = [
    {
        "type": "text",
        "text": system_prompt,
        "cache_control": {"type": "ephemeral"},
    }
]

response = client.messages.create(
    model=model, max_tokens=1000,
    tools=tools_clone, system=system, messages=messages,
)
print(response.usage)   # cache_creation_input_tokens / cache_read_input_tokens
```

## Numbers and limits

- Default cache lifetime is 5 minutes. Each reuse refreshes the timer at no extra cost.
- A 1-hour lifetime is available at a higher cache-write price (the course gives no figure).
- Up to 4 cache breakpoints per request.
- Minimum cacheable content for Claude Haiku 4.5 (the course model) is 4,096 tokens. It counts the total of the cached blocks, not each block.
- Content under the minimum is not cached and no error is returned. Both usage counters stay at 0.
- The in-action lesson uses a 6K-token coding assistant system prompt as its example of a prompt worth caching.

## Course vs current API (November 2026)

- The rules hold. Matching is on the prefix in the render order tools -> system -> messages, and any byte change invalidates everything after it.
- Still a maximum of 4 breakpoints per request.
- The minimum cacheable prefix depends on the model (512 to 4096 tokens). Shorter prefixes silently do not cache.
- A top-level `cache_control: {"type": "ephemeral"}` on the request turns on automatic caching, without placing breakpoints by hand.
- Verify with `usage.cache_read_input_tokens` on the second call.

## Pitfalls

- Expecting caching without a breakpoint (or the top-level setting). It is off by default.
- Small edits, timestamps or reordered tools before the breakpoint. Each one forces a new cache write.
- A prefix under the minimum. Nothing fails, nothing caches, both counters read 0.
- Gaps between requests longer than 5 minutes with the default lifetime. The cache has expired.
- Using shorthand string content where you need a `cache_control` field.

## See also

[[extended-thinking]], [[course-vs-current-api]]

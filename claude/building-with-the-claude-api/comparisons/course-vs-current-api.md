---
tags:
  - claude
  - claude-api
  - comparison
  - drift
status: to-review
source: claude-api-reference
course: building-with-the-claude-api
---

# Course vs current API (November 2026)

The Academy course was recorded for earlier models (its first lesson uses `claude-haiku-4-5`). The concepts still hold, but several request shapes changed. This note lists what to write differently today. The source is the Claude API reference as of November 2026, not the course.

## Models

| Model | ID | Context | Input / output per million tokens |
| --- | --- | --- | --- |
| Claude Opus 5.5 | `claude-opus-5-5` | 1M | $4 / $20 |
| Claude Sonnet 5.5 | `claude-sonnet-5-5` | 1M | $2 / $10 |
| Claude Haiku 5.5 | `claude-haiku-5-5` | 1M | $0.10 / $0.50 |
| Claude Fable 5.2 | `claude-fable-5-2` | 1M | $8 / $40 |

Opus is the default choice, Fable is the most capable model and Haiku the cheapest. Model IDs have no date suffix. `client.models.list()` and `client.models.retrieve(id)` return the live context window and capabilities.

## What changed since the course

| Topic | Course pattern | Current API |
| --- | --- | --- |
| Sampling | `temperature` to tune randomness | `temperature`, `top_p` and `top_k` return a 400 on recent models (Opus 4.7 and later, Sonnet 5 and later, Haiku 5.5, Fable, with non-default values) and on every model from API version `2026-10-21`. Steer style through the prompt instead. |
| Prefill | Last assistant message to force a format (for example an opening `{`) plus stop sequences | Assistant prefill returns a 400 on Claude 4.6 and later. Use structured outputs. |
| Structured data | Prefill and stop sequences | `output_config: {format: {...}}` or `client.messages.parse()` with a schema. The older `output_format` parameter is deprecated. |
| Extended thinking | `thinking: {type: "enabled", budget_tokens: N}` | `thinking: {type: "adaptive"}` with `output_config: {effort: ...}` (`low`, `medium`, `high`, `xhigh`, `max`). `budget_tokens` is rejected on the newest models. On Opus 5.5 thinking cannot be turned off, only lowered through effort. |
| Thinking output | Readable thinking text | The raw chain of thought is never returned. Display is `omitted` by default, `display: "summarized"` returns a summary. Pass thinking blocks back unchanged. |
| Forced tool use | `tool_choice: {type: "tool", name: ...}` | Returns a 400 on Opus 5.5, Sonnet 5.5 and Fable 5.1/5.2. Use `auto` with an instruction naming the tool, `strict: true` on the tool, or structured outputs. |
| Tool loop | Hand-written `while` loop | Still valid. The SDK Tool Runner (`client.beta.messages.tool_runner` with `@beta_tool`) can run the loop for you. |
| Fine-grained tool streaming | Beta header | Generally available. Set `eager_input_streaming: true` on the tool and use `client.messages.stream(...)`. Validate the partial JSON before running the tool. |
| Web search | `web_search_20250305` | `web_search_20260209` (with dynamic filtering) on current models. A `web_fetch_20260209` tool also exists. |
| Text editor | Earlier tool versions | `{"type": "text_editor_20250728", "name": "str_replace_based_edit_tool"}`, no input schema. |
| Code execution | Beta tool and Files API beta header | `code_execution_20260521` (result block `bash_code_execution_tool_result`). Files API is out of beta: `client.files.upload(...)`, no header. |
| Prompt caching | Manual `cache_control` breakpoints | Still valid (max 4 breakpoints). A top-level `cache_control` on the request turns on automatic caching. The minimum cacheable prefix depends on the model (512 to 4,096 tokens). |
| Citations | `citations: {enabled: true}` on documents | Unchanged, but incompatible with structured outputs (400). |
| MCP | Your own client calling an MCP server | Still valid. The Messages API can also call remote MCP servers itself (MCP connector, beta). |
| Agents | Workflows and agents built by hand | Still the right mental model. New options: Claude Managed Agents (Anthropic hosts the loop and a sandbox, beta) and the Claude Agent SDK (Claude Code as a library). |
| Credentials | `ANTHROPIC_API_KEY` in a `.env` file | Still works. `ant auth login` (Anthropic CLI) stores a profile the SDKs pick up without an environment variable. |

## Decision rule

- Learn the concepts from the course, then write the request shapes from this table.
- When a course snippet returns a 400 on a recent model, check this note first (sampling, prefill, `budget_tokens`, forced `tool_choice`).

## See also

[[claude/building-with-the-claude-api/README|Course index]], [[cheat-sheet]], the Anki cards tagged `drift`.

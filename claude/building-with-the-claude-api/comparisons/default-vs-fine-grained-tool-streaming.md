---
tags:
  - claude
  - claude-api
  - comparison
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - fine-grained-tool-calling
---

# Default vs fine-grained tool streaming

How tool arguments reach you when streaming.

|  | Default streaming | Fine-grained tool calling |
| --- | --- | --- |
| Setting | Nothing extra | `"eager_input_streaming": True` on the tool |
| API-side JSON validation | On, per complete top-level key | Off |
| Chunk timing | Buffered, then sent in bursts | As soon as Claude generates them |
| Invalid JSON | Caught by the API (may wrap bad values in strings) | Can reach your code, for example `undefined` |
| Your code | Read `input_json` events | Read `input_json` events and handle `JSONDecodeError` |
| Fit | Most applications | Live progress, early processing of partial arguments |

## Decision rule

- No visible lag problem, keep the default.
- Users need to watch arguments appear, or you process partial input, and you can handle broken JSON, use fine-grained.

## See also

[[fine-grained-tool-calling]], [[tool-use-loop]]

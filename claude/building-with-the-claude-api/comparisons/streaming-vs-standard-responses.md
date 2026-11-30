---
tags:
  - claude
  - claude-api
  - api-access
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - response-streaming
---

# Streaming vs standard responses

Wait for the whole reply, or show it as it is written.

|  | Standard response | Streaming |
| --- | --- | --- |
| How to call | `client.messages.create(...)` | `create(..., stream=True)` or `client.messages.stream(...)` |
| What comes back | One complete message | An initial response, then a series of events in one request |
| User experience | Spinner until the end (10 to 30 s for long answers) | Text appears word by word |
| Where the text is | `message.content[0].text` | `ContentBlockDelta` events, or `stream.text_stream` |
| Full message for storage | The response itself | `stream.get_final_message()` after the loop |
| Code complexity | Lowest | Event loop, or the SDK text helper |

## Decision rule

- A user is watching a chat UI and replies can be long, so stream.
- A batch job or eval pipeline only needs the final result, so a standard call is enough.
- When you stream and also need to store or process the reply, call `get_final_message()` after the text loop.

## See also

[[response-streaming]], [[api-request-lifecycle]]

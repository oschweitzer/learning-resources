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
  - tool-functions
  - tool-schemas
  - the-text-edit-tool
  - the-web-search-tool
---

# Custom tools vs built-in tools

Who writes the schema, and who runs the code.

|  | Custom tool (for example `get_current_datetime`) | Text editor tool | Web search tool |
| --- | --- | --- | --- |
| Schema | You write `name`, `description`, `input_schema` | Built into Claude, you send a short stub | Built in, you send `type`, `name` and options |
| Implementation | You write and run the function | You write the file handlers | Anthropic runs it, no code from you |
| Tool result | You send a `tool_result` block | You send a `tool_result` block | Comes back inside Claude's reply (search result blocks, citations) |
| Options | Whatever your schema defines | Version stub depends on the model | `max_uses`, `allowed_domains` |
| Typical use | Your APIs, databases, actions | Reading and editing files, coding assistants | Current events, fact-checking, authoritative sources |

## Decision rule

- Access to your own systems or actions, custom tool.
- Claude must read or change files, text editor tool (and you implement the file operations).
- Claude needs fresh public information, web search tool, optionally restricted with `allowed_domains`.

## See also

[[tool-use-basics]], [[tool-schemas]], [[built-in-tools]], [[tool-use-loop]]

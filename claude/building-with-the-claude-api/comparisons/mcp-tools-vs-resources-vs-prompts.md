---
tags:
  - claude
  - claude-api
  - mcp
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - defining-tools-with-mcp
  - defining-resources
  - accessing-resources
  - defining-prompts
  - prompts-in-the-client
  - enhancements-with-mcp-servers
---

# MCP tools vs resources vs prompts

The three things an MCP server can expose. The course calls them tools for taking actions, resources for accessing data and prompts for templates. The "who triggers it" row follows the course's own examples.

|  | Tools | Resources | Prompts |
| --- | --- | --- | --- |
| Purpose | Perform an action | Expose data (like a GET handler) | Ship a tested set of messages |
| Who triggers it in the course | Claude, via a tool use request | The app, when the user types `@doc` | The user, via a slash command |
| Server decorator | `@mcp.tool` | `@mcp.resource(uri, mime_type=...)` | `@mcp.prompt` |
| Client methods | `list_tools`, `call_tool` | `read_resource` | `list_prompts`, `get_prompt` |
| What reaches Claude | Tool result in a follow-up message | Content injected into the prompt | Messages sent as the conversation |
| Course example | `read_doc_contents`, `edit_document` | `docs://documents`, `docs://documents/{doc_id}` | `format` (rewrite a doc in Markdown) |

## Decision rule

- Claude must decide to do something or change state -> tool.
- The app already knows which data to add to the context -> resource (saves a tool call).
- Users repeat a task that benefits from expert wording -> prompt.

## See also

[[mcp-server-tools-and-inspector]], [[mcp-resources]], [[mcp-prompts]], [[mcp-overview]]

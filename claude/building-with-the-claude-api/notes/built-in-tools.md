---
tags:
  - claude
  - claude-api
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - the-text-edit-tool
  - the-web-search-tool
---

# Built-in tools (text editor and web search)

## What it is for

Tools that Anthropic defines for you. The text editor tool lets Claude read and change files, which turns it into a software engineer inside your app. The web search tool lets Claude search the internet for current or specialised information without you writing any search code.

## Key concepts

- The text editor tool can view a file or directory, view a range of lines, replace text, create files and insert text at a given line.
- Its schema is built into Claude, but you write the implementation. Claude knows how to ask for file operations and your code carries them out.
- You send only a small stub (`type` plus `name`). Claude expands it into the full specification behind the scenes.
- The stub depends on the model. The course picks `text_editor_20250124` / `str_replace_editor` for claude-3 models and `text_editor_20250728` / `str_replace_based_edit_tool` otherwise.
- Course prompts were "Open the ./main.py file and summarize its contents", then a request to write a pi function in main.py and create a test.py with unit tests.
- It fits apps that edit files programmatically, environments without a full code editor, or adding file editing to a Claude-powered product.
- The web search tool runs entirely on Anthropic's side. You only provide a schema and Claude decides when a search helps.
- Web search is on for your organisation unless an admin turned it off in the Claude Console.
- `type` and `name` are required. `max_uses` is optional and caps the number of searches in one turn, because Claude may run follow-up searches.
- `allowed_domains` restricts searches to chosen sites. The course uses `["nih.gov"]` for medical and exercise advice.
- A web search reply contains text blocks, a server tool use block with the exact query, a web search tool result block holding web search result blocks (title and URL), and citations with the supporting text.
- Suggested rendering is text as normal content, results as a source list at the top, and citations inline with domain, title, URL and quoted text. This makes the answer traceable.
- Web search suits current events, specialised information not in training data, fact-checking and research that must be up to date.

## Code (Python SDK)

```python
def get_text_edit_schema(model):
    if model.startswith("claude-3"):
        return {"type": "text_editor_20250124", "name": "str_replace_editor"}
    return {"type": "text_editor_20250728", "name": "str_replace_based_edit_tool"}

web_search_schema = {
    "type": "web_search_20250305",
    "name": "web_search",
    "max_uses": 5,
    "allowed_domains": ["nih.gov"],
}
```

## Numbers and limits

- The course example sets `max_uses` to 5.

## Course vs current API (November 2026)

- The current web search version is `web_search_20260209`, with a matching `web_fetch_20260209` fetch tool. Older models use `web_search_20250305`, the version taught in the course.
- The text editor for current models is `{"type": "text_editor_20250728", "name": "str_replace_based_edit_tool"}`, schema-less, which matches the course's non claude-3 branch.
- Server tool errors (web search) come back as result blocks containing an error object, not as exceptions. Check the block content.

## Pitfalls

- Expecting the text editor tool to touch files by itself. Nothing happens until your code handles each command.
- Sending a full input schema for the text editor instead of the short stub.
- Mixing up the stub versions and names between model generations.
- Leaving `max_uses` unset and getting more searches than you want.
- Showing the answer without its sources, which hides where facts came from.

## See also

[[custom-tools-vs-built-in-tools]], [[tool-use-loop]], [[tool-schemas]]

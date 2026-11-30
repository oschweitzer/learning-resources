---
tags:
  - claude
  - claude-api
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - tool-schemas
---

# Tool schemas

## What it is for

After writing a tool function, you describe it to Claude with a JSON schema. Claude reads the schema as documentation to decide when to call the tool and with which arguments.

## Key concepts

- JSON Schema is a general data validation specification that predates AI. The AI world adopted it because it describes function parameters well.
- A tool definition has three parts. `name` is a clear identifier such as `get_weather`. `description` says what the tool does, when to use it and what it returns. `input_schema` is the JSON schema of the arguments.
- The description is what Claude uses to decide whether to call the tool, so it deserves care.
- Aim for 3 to 4 sentences in the description, covering what the tool does, when to use it and what data it returns, plus a detailed description for each argument.
- You do not have to write schemas by hand. Paste the function into Claude, attach the Anthropic tool use documentation, and ask for a valid JSON schema that follows its best practices.
- Naming convention used in the course is `function_name` for the function and `function_name_schema` for its schema.
- An empty `required` list makes every argument optional.
- Wrapping the dict in `ToolParam` (from `anthropic.types`) adds type checking. It is optional and does not change behaviour.

## Code (Python SDK)

```python
from anthropic.types import ToolParam

get_current_datetime_schema = ToolParam({
    "name": "get_current_datetime",
    "description": "Returns the current date and time formatted according to the specified format",
    "input_schema": {
        "type": "object",
        "properties": {
            "date_format": {
                "type": "string",
                "description": "A string specifying the format of the returned datetime. Uses Python's strftime format codes.",
                "default": "%Y-%m-%d %H:%M:%S",
            }
        },
        "required": [],
    },
})
```

## Numbers and limits

- Description length recommended by the course is 3 to 4 sentences.

## Course vs current API (November 2026)

- `strict: true` can now be set as a top-level field on the tool definition so Claude's inputs always match the schema. It needs `additionalProperties: false` and a `required` list in `input_schema`.
- Forcing a tool with `tool_choice` `{"type": "any"}` or `{"type": "tool", "name": ...}` returns a 400 error on Claude Opus 5.5, Sonnet 5.5 and Fable 5.1/5.2. Use `auto` with an instruction that names the tool, `strict: true`, or structured outputs (`output_config.format`) instead.
- Current model IDs are claude-opus-5-5 (default), claude-sonnet-5-5, claude-haiku-5-5 and claude-fable-5-2.

## Pitfalls

- A one-line description that does not say when the tool should be used.
- Argument descriptions left empty, so Claude guesses formats (here, strftime codes).
- Marking an argument as required when the function has a default, or the reverse.
- Schema name and function name drifting apart, which breaks routing later.

## See also

[[tool-use-basics]], [[tool-use-loop]], [[custom-tools-vs-built-in-tools]]

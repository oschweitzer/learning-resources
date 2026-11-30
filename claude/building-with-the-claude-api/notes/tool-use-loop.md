---
tags:
  - claude
  - claude-api
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - handling-message-blocks
  - sending-tool-results
  - multi-turn-conversations-with-tools
  - implementing-multiple-turns
  - using-multiple-tools
---

# Tool use loop

## What it is for

The mechanics of a tool call from start to finish. Passing schemas, reading the multi-block reply, running the function, returning a `tool_result`, and looping until Claude stops asking for tools. This is what lets Claude chain several tools to answer one question.

## Key concepts

- Pass tools with the `tools` parameter of `client.messages.create`, as a list of schemas.
- When Claude wants a tool, the assistant message `content` is a list of blocks (also called parts). Usually a text block explaining what it is doing, then a `tool_use` block.
- A `tool_use` block carries an `id`, the tool `name`, the `input` as a dict, and `type: "tool_use"`.
- Claude keeps no history. Append the whole `response.content` as the assistant message, not only the text, or the tool request is lost.
- Find the tool block by type, never by position. Claude does not always write text first, so `response.content[1]` can raise `IndexError`.
- Call the function by unpacking the dict, `get_current_datetime(**tool_use.input)`.
- Send the result back in a user message containing a `tool_result` block with `tool_use_id` (must match the request `id`), `content` (output as a string) and `is_error`.
- Claude can request several tools in one reply ("What's 10 + 10 and what's 30 + 30?"). Each has its own ID, and IDs let Claude match results even if they come back in a different order.
- The follow-up request still includes the `tools` list, even if no further call is expected, because Claude needs the schemas to understand the tool blocks in the history.
- Some questions need tools in sequence. "What day is 103 days from today?" needs `get_current_datetime`, then `add_duration_to_datetime`.
- The loop checks `stop_reason`. If it is `"tool_use"`, run the tools and loop again. Anything else means Claude has its final answer.
- If a tool raises, still send a `tool_result`, with the error text as content and `is_error: True`, so Claude can react.
- A `run_tool` router maps tool names to functions. Adding a tool means four steps: write the function, write the schema, add the schema to the tools list, add a branch in `run_tool`.
- Helpers are refactored so `add_user_message` accepts a string, a list of blocks or a `Message`, `chat` accepts `tools` and returns the full message, and `text_from_message` joins the text blocks for display.

## Code (Python SDK)

```python
def run_conversation(messages):
    while True:
        response = chat(messages, tools=[
            get_current_datetime_schema,
            add_duration_to_datetime_schema,
            set_reminder_schema,
        ])
        add_assistant_message(messages, response)
        print(text_from_message(response))

        if response.stop_reason != "tool_use":
            break

        tool_results = run_tools(response)
        add_user_message(messages, tool_results)
    return messages

def run_tools(message):
    results = []
    for req in [b for b in message.content if b.type == "tool_use"]:
        try:
            output = run_tool(req.name, req.input)
            results.append({"type": "tool_result", "tool_use_id": req.id,
                            "content": json.dumps(output), "is_error": False})
        except Exception as e:
            results.append({"type": "tool_result", "tool_use_id": req.id,
                            "content": f"Error: {e}", "is_error": True})
    return results
```

## Numbers and limits

- The multi-tool test asked for a reminder 177 days after 1 January 2050. Claude used `add_duration_to_datetime` then `set_reminder` and landed on 27 June 2050.

## Course vs current API (November 2026)

- Parallel tool use is on by default. Return all `tool_result` blocks for one assistant turn in a single user message (the course's `run_tools` already does this). Mark failed tools with `is_error: true`.
- The SDK Tool Runner (`client.beta.messages.tool_runner` with the `@beta_tool` decorator) automates this whole loop.
- Always treat `tool_use.input` as parsed JSON. Never extract arguments by string matching on text.
- The default model is now claude-opus-5-5.

## Pitfalls

- Indexing `response.content[1]` instead of filtering on `type == "tool_use"`.
- Appending only the text of the assistant reply, which drops the `tool_use` block and breaks the next call.
- A `tool_use_id` that does not match the request `id`.
- Dropping the `tools` parameter on the follow-up call.
- Letting a tool exception escape instead of returning an `is_error` result.
- Looping on something other than `stop_reason == "tool_use"`.

## See also

[[tool-use-basics]], [[tool-schemas]], [[fine-grained-tool-calling]], [[custom-tools-vs-built-in-tools]]

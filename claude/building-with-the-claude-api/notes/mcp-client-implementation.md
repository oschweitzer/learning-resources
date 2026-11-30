---
tags:
  - claude
  - claude-api
  - mcp
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - implementing-a-client
---

# MCP client implementation

## What it is for

The client lets the application reach the MCP server. The CLI needs two things from it: the list of tools to send to Claude, and a way to run a tool when Claude asks for one.

## Key concepts

- The client has two layers. `ClientSession` (from the MCP Python SDK) is the real connection to the server. A custom `MCPClient` class wraps it to make it easier to use and to clean up resources automatically.
- `list_tools()` calls `session().list_tools()` and returns `result.tools`.
- `call_tool(tool_name, tool_input)` passes the name and the input chosen by Claude to `session().call_tool(...)` and returns a `CallToolResult`.
- The client is started as an async context manager with the command that launches the server (`uv run mcp_server.py`).
- End to end, the app lists tools, sends them to Claude with the question, Claude picks `read_doc_contents`, the app runs it through the client and sends the result back for the final answer.
- Later lessons add `read_resource`, `list_prompts` and `get_prompt` to the same class (see [[mcp-resources]] and [[mcp-prompts]]).

## Code (Python SDK)

```python
async def list_tools(self) -> list[types.Tool]:
    result = await self.session().list_tools()
    return result.tools

async def call_tool(self, tool_name: str, tool_input: dict) -> types.CallToolResult | None:
    return await self.session().call_tool(tool_name, tool_input)

async with MCPClient(command="uv", args=["run", "mcp_server.py"]) as client:
    print(await client.list_tools())
```

## Course vs current API (November 2026)

- With the Messages API MCP connector you can skip writing a client for remote servers. Declare the server in `mcp_servers` and reference it with an `mcp_toolset` entry in `tools` (beta `mcp-client-2025-11-20`). The course client is still how you reach a local stdio server.

## Pitfalls

- Using the raw session without cleanup. The wrapper class exists because the session must be closed properly.
- Expecting Claude to call the server. Your code calls `call_tool` and returns the result to Claude.

## See also

[[mcp-overview]], [[mcp-server-tools-and-inspector]], [[mcp-resources]], [[mcp-prompts]]

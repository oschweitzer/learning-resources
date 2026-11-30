---
tags:
  - claude
  - claude-api
  - mcp
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - project-setup
  - defining-tools-with-mcp
  - the-server-inspector
---

# MCP server tools and the inspector

## What it is for

The hands-on project is a CLI chatbot over a set of in-memory documents. A custom MCP server exposes document tools, and an MCP client in the app talks to it. The MCP Python SDK turns plain Python functions into tools, and the MCP Inspector lets you test the server without wiring it to Claude.

## Key concepts

- The project has `main.py`, `mcp_client.py` and `mcp_server.py`. You add your API key to `.env`, install with uv (recommended) or pip, then run `uv run main.py` or `python main.py`.
- In real projects you usually build either a client or a server, not both. A server exposes your service to other developers, a client connects to existing servers. The course builds both only to show how they talk.
- Before building the next layer, ask the running system a question whose answer you already know (for example "what's 1+1?" should return 2). A verified baseline is the only one you can debug against.
- `FastMCP("DocumentMCP", log_level="ERROR")` creates a whole server in one line.
- `@mcp.tool(name=..., description=...)` generates the JSON schema from type hints. Pydantic `Field(description=...)` documents each argument for Claude.
- The two tools are `read_doc_contents` (read a doc by ID) and `edit_document` (find and replace with `old_str` and `new_str`).
- Tools raise `ValueError` with a clear message when the doc ID is unknown, so Claude can understand the error and react.
- SDK benefits named by the course are automatic schema generation, readable code, Pydantic validation, less boilerplate and IDE type support.
- The inspector is a browser UI started with `mcp dev mcp_server.py` (or `npx @modelcontextprotocol/inspector mcp run mcp_server.py` without uv). It has sections for Resources, Prompts and Tools. You list tools, fill parameters and run them, and you can chain calls (edit, then read again to check).

## Code (Python SDK)

```python
from mcp.server.fastmcp import FastMCP
from pydantic import Field

mcp = FastMCP("DocumentMCP", log_level="ERROR")

@mcp.tool(
    name="read_doc_contents",
    description="Read the contents of a document and return it as a string.",
)
def read_document(doc_id: str = Field(description="Id of the document to read")):
    if doc_id not in docs:
        raise ValueError(f"Doc with id {doc_id} not found")
    return docs[doc_id]
```

## Numbers and limits

- The project pins version 1 of the MCP Python SDK (`"mcp[cli]<2"`).
- The inspector dev server runs on port 6277.
- Inspector version 2 (what `mcp dev` starts now) needs Node.js 22.19 or later.

## Pitfalls

- MCP Python SDK version 2 renamed `FastMCP` to `MCPServer`, so the course import fails on it. Pin `<2` when following the course.
- Inspector v2 differs from the course video. You toggle the switch on the server card instead of clicking Connect, tools appear without a List Tools button, and Run Tool is now Execute Tool.
- Testing through the full app first. The inspector isolates the server so you debug one layer at a time.

## See also

[[mcp-overview]], [[mcp-client-implementation]], [[mcp-resources]], [[mcp-prompts]]

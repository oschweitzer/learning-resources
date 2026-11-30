---
tags:
  - claude
  - claude-api
  - mcp
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - introducing-mcp
  - mcp-clients
---

# MCP overview

## What it is for

Model Context Protocol (MCP) is a communication layer that gives Claude tools and context without you writing the integration code yourself. The work of defining and running tools moves from your server to dedicated MCP servers, each one acting as an interface to an outside service (GitHub, AWS and so on).

## Key concepts

- The architecture has an MCP client (living in your server) that connects to one or more MCP servers. Each server can expose tools, prompts and resources.
- Without MCP, a GitHub chatbot would need you to write a schema and a function for every GitHub feature (repos, pull requests, issues, projects). With MCP, a server already packages those tools.
- Anyone can write an MCP server. Service providers often publish an official one.
- Compared with calling an API directly, MCP gives you tool schemas and functions that are already written. With a direct API call you author the tool definitions yourself.
- MCP is not a replacement for tool use. The two are complementary. MCP answers the question of who writes and maintains the tools.
- The MCP client is the bridge to MCP servers and handles message passing and protocol details.
- MCP is transport agnostic. The common setup runs client and server on the same machine over standard input/output (stdio), but HTTP, WebSockets and other network protocols also work.
- The main message pairs are `ListToolsRequest` / `ListToolsResult` (what tools do you offer?) and `CallToolRequest` / `CallToolResult` (run this tool with these arguments).

## Complete flow example

1. The user asks "What repositories do I have?" and the query reaches your server.
2. Your server asks the MCP client for tools. The client sends `ListToolsRequest` and gets `ListToolsResult`.
3. Your server calls Claude with the question and the tool list.
4. Claude answers with a tool use request.
5. Your server asks the MCP client to run the tool. The client sends `CallToolRequest`, and the MCP server calls GitHub.
6. The data comes back as `CallToolResult` through the client to your server.
7. Your server sends the tool result to Claude in a follow-up message.
8. Claude writes the final answer, which your server returns to the user.

## Course vs current API (November 2026)

- The Messages API now has an MCP connector, so the API itself can call a remote MCP server without an MCP client in your code. It needs both `mcp_servers=[{"type": "url", "url": ..., "name": ...}]` and `tools=[{"type": "mcp_toolset", "mcp_server_name": <same name>}]`, with the beta `mcp-client-2025-11-20`.
- The course runs on Claude Haiku 4.5. Current models are claude-opus-5-5 (default), claude-sonnet-5-5, claude-haiku-5-5 and claude-fable-5-2.

## Pitfalls

- Saying "MCP is just tool use". Claude still uses tools in the normal way. MCP only changes who provides them.
- Forgetting that your own server still runs the loop in the course design. Claude never talks to the MCP server directly, your server relays everything.

## See also

[[mcp-client-implementation]], [[mcp-server-tools-and-inspector]], [[mcp-resources]], [[mcp-prompts]], [[mcp-tools-vs-resources-vs-prompts]]

---
tags:
  - claude
  - claude-api
  - mcp
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - defining-prompts
  - prompts-in-the-client
---

# MCP prompts

## What it is for

Prompts let an MCP server ship pre-built, well-tested instructions that clients use instead of writing their own. A user could type "convert report.pdf to markdown" and get a result, but a prompt written and tested by the server author gives more consistent, higher-quality output.

## Key concepts

- A prompt is a list of user and assistant messages that the client can send straight to Claude.
- You declare one with `@mcp.prompt(name=..., description=...)` and return a list of `base.Message` objects (for example `base.UserMessage(prompt)`), imported from `mcp.server.fastmcp.prompts`.
- Prompt functions take arguments (here `doc_id`) that are interpolated into the template.
- The course `format` prompt asks Claude to rewrite a document in Markdown, to use the `edit_document` tool, and to reply with the final doc without explaining the changes. Prompts are designed to work together with the server's tools.
- On the client, `list_prompts()` returns `result.prompts` and `get_prompt(name, args)` returns `result.messages`. The args dict keys are passed to the prompt function as keyword arguments.
- In the CLI, prompts appear as slash commands. The user picks a prompt, picks its arguments (the doc ID), and the messages go to Claude, which can then call tools to finish the job.
- You can check prompts in the inspector's Prompts section, which shows the generated messages with the variables filled in.
- Best practices from the course are to stay close to the server's purpose, write detailed and specific instructions, test with varied inputs, give clear descriptions and design prompts around the server's tools and resources.

## Code (Python SDK)

```python
from mcp.server.fastmcp.prompts import base

@mcp.prompt(name="format", description="Rewrites the contents of the document in Markdown format.")
def format_document(doc_id: str = Field(description="Id of the document to format")) -> list[base.Message]:
    prompt = f"Reformat the document {doc_id} in Markdown. Use the 'edit_document' tool..."
    return [base.UserMessage(prompt)]

# client side
async def get_prompt(self, prompt_name, args: dict[str, str]):
    result = await self.session().get_prompt(prompt_name, args)
    return result.messages
```

## Pitfalls

- In the course CLI, pressing Enter on a highlighted prompt before choosing an option crashes the app. Press the space bar to list options, highlight one, then press Enter.
- Writing vague prompts. A prompt should carry expertise the user could not easily produce alone.
- Passing args whose keys do not match the prompt function's parameters.

## See also

[[mcp-overview]], [[mcp-client-implementation]], [[mcp-resources]], [[mcp-tools-vs-resources-vs-prompts]]

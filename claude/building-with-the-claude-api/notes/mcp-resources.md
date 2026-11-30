---
tags:
  - claude
  - claude-api
  - mcp
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - defining-resources
  - accessing-resources
---

# MCP resources

## What it is for

Resources let an MCP server expose data to clients, much like GET handlers in an HTTP server. They suit cases where you fetch information rather than perform an action. The course example is an `@document_name` mention feature: typing `@` lists documents for autocomplete, and sending the message injects the chosen document's content into the prompt.

## Key concepts

- The client sends a `ReadResourceRequest` with a URI and the server returns the data. The URI is the address of the resource.
- A direct resource has a static URI such as `docs://documents` (list all doc IDs).
- A templated resource has parameters in the URI such as `docs://documents/{doc_id}`. The SDK parses the parameters and passes them to the function as keyword arguments.
- Resources are declared with `@mcp.resource(uri, mime_type=...)`. The MIME type is a hint to the client (`application/json`, `text/plain` or any valid type).
- The SDK serialises return values for you, so you return a Python list or string, not a JSON string.
- In the inspector, static resources appear under Resources and templated ones under Resource Templates.
- On the client, `read_resource(uri)` calls `session().read_resource(AnyUrl(uri))` and takes `result.contents[0]`. If the content is `TextResourceContents` with MIME type `application/json`, it parses it with `json.loads`, otherwise it returns the text.
- Because the content goes straight into the prompt, Claude does not need a tool call to read the document. The course presents this as faster and more efficient.

## Code (Python SDK)

```python
@mcp.resource("docs://documents", mime_type="application/json")
def list_docs() -> list[str]:
    return list(docs.keys())

@mcp.resource("docs://documents/{doc_id}", mime_type="text/plain")
def fetch_doc(doc_id: str) -> str:
    if doc_id not in docs:
        raise ValueError(f"Doc with id {doc_id} not found")
    return docs[doc_id]

# client side
async def read_resource(self, uri: str) -> Any:
    result = await self.session().read_resource(AnyUrl(uri))
    resource = result.contents[0]
    if isinstance(resource, types.TextResourceContents):
        if resource.mimeType == "application/json":
            return json.loads(resource.text)
        return resource.text
```

## Pitfalls

- Using a tool to fetch read-only data that the app could inject directly. Resources expose data, tools perform actions.
- Mismatching names. The placeholder in the templated URI must match the function parameter name.
- Ignoring the MIME type on the client and handing raw JSON text to the rest of the app.
- Forgetting the imports `json` and `from pydantic import AnyUrl` on the client.

## See also

[[mcp-overview]], [[mcp-client-implementation]], [[mcp-prompts]], [[mcp-tools-vs-resources-vs-prompts]]

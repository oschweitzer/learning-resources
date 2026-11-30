---
tags:
  - claude
  - claude-api
  - summary
status: to-review
source: claude-academy
course: building-with-the-claude-api
---

# Cheat sheet: building with the Claude API

The whole course on one page, section by section. Figures come from the course unless marked "today", which means the API as of November 2026 (details in [[course-vs-current-api]]).

## 1. Accessing the API

- Call the API from your own server, never from a browser or mobile app, because a key shipped to a client can be extracted.
- Every request carries an API key, a model, a list of messages and `max_tokens`. `max_tokens` is a ceiling, not a target.
- Generation stops at `max_tokens`, at a natural end of turn, or at a stop sequence. The response holds the content, `usage` (input and output tokens) and `stop_reason`.
- The API is stateless. You keep the conversation and resend every user and assistant message on each turn.
- The system prompt goes in the `system` parameter. Leave the parameter out rather than passing `None`.
- Streaming sends events in order (message start, content block start, deltas, block stop, message delta, message stop). In Python, `client.messages.stream(...)` gives `text_stream`, and `get_final_message()` returns the whole reply.
- The course teaches temperature (low for facts and code, high for brainstorming) and JSON through prefill plus stop sequences. Today both return a 400 on recent models. Use structured outputs (`output_config.format` or `client.messages.parse()`) instead.

```python
from anthropic import Anthropic

client = Anthropic()  # reads ANTHROPIC_API_KEY
messages = [{"role": "user", "content": "Explain RAG in one sentence."}]
response = client.messages.create(
    model="claude-opus-5-5",  # today. The course uses Haiku 4.5
    max_tokens=1000,
    system="You are a concise teacher.",
    messages=messages,
)
messages.append({"role": "assistant", "content": response.content})
```

## 2. Prompt evaluation

- Testing a prompt once or twice misses the edge cases real users will hit. An eval pipeline scores the prompt on a dataset.
- The loop has five steps: draft a prompt, build a dataset, run it through Claude, grade the outputs, then change the prompt and compare scores.
- A fast model such as Haiku can generate the test dataset as JSON.
- A first score is only a baseline. What matters is whether the next version scores higher.
- Code graders check format, syntax, length and keywords. Model graders judge quality and instruction following. Humans are the most flexible but the slowest.
- Ask a model grader for strengths, weaknesses and reasoning before the score, otherwise its scores bunch around the middle.

## 3. Prompt engineering

- Iterate: set a goal, write the prompt, run the eval, apply one technique, run it again.
- Be clear and direct. Open with an instruction that starts with a verb, not a question.
- Be specific. Give output guidelines (length, format, elements, tone) in almost every prompt, and process steps for troubleshooting or decisions.
- Wrap data in XML tags with names you invent (`<sales_records>`, `<my_code>`) so Claude can tell content from instructions.
- Give examples in `<sample_input>` and `<ideal_output>` tags, taken from your best-scoring eval outputs, with a line on why each one is good.

## 4. Tool use

- Claude never runs a tool. It returns a `tool_use` block, your code runs the function and sends back a `tool_result` block (`tool_use_id`, `content`, `is_error`) in a user message.
- A tool definition is a `name`, a `description` of three or four sentences, and an `input_schema` in JSON Schema.
- Tool functions should validate inputs and raise clear errors, because Claude reads the error and can retry.
- The loop keeps going while `stop_reason == "tool_use"`. Append the whole `response.content`, find blocks by type, and send `tools` on every call.
- Today, return all results from one turn in a single user message, and do not force a tool with `tool_choice` on the newest models (it returns a 400). The SDK Tool Runner can drive the loop.
- Fine-grained tool streaming (`eager_input_streaming: true`) streams arguments sooner but can deliver invalid JSON, so guard the parse.
- The text editor tool only needs a stub definition, and you write the file handlers. Web search runs on Anthropic's side, with `max_uses` and `allowed_domains` options.

## 5. RAG

- Retrieval augmented generation splits documents ahead of time and sends only the relevant chunks. It trades simplicity for scale, cost and speed compared with stuffing the whole document into the prompt.
- Ahead of time you chunk, embed and store. For each query you embed the question with the same model, search, and build the prompt.
- Chunking by size with overlap works on anything (code included). Sentence-based suits most prose. Structure-based gives the cleanest chunks when you control the format. Semantic chunking is the most relevant but the most expensive.
- Anthropic has no embedding model, so the course uses VoyageAI. Cosine similarity runs from -1 to 1, and cosine distance is one minus similarity.
- Embeddings miss exact identifiers. BM25 weights rare terms heavily, so hybrid search combines both.
- Reciprocal rank fusion merges result lists by rank: each index adds 1/(k + rank) to a document's score.

## 6. Features of Claude

- Extended thinking adds a thinking block before the answer. Try prompt improvements first. The course sets `budget_tokens` (minimum 1,024, below `max_tokens`). Today use `thinking: {type: "adaptive"}` with `output_config.effort`.
- Images and PDFs go in as base64 blocks placed before the question. A PDF uses a `document` block with `application/pdf`.
- Citations need `citations: {enabled: true}` (and a title) on each document block. Each citation returns the cited text, the document and its location.
- Prompt caching is off by default. Mark a block with `cache_control: {"type": "ephemeral"}`, and everything up to it is cached for 5 minutes, refreshed on each hit.
- The cache needs an exact prefix match, in the order tools, system, messages. A request takes up to 4 breakpoints, and prefixes below the model's minimum silently do not cache. Check `usage.cache_read_input_tokens`.
- Code execution runs Python in an isolated container with no network. Upload data with the Files API and read output files back by ID.

## 7. Model Context Protocol

- MCP moves tool definitions and their execution out of your server into MCP servers. It complements tool use rather than replacing it.
- An MCP server exposes three primitives. Tools perform actions, resources expose data through a URI (`docs://documents/{doc_id}`), and prompts are tested message templates users reach through slash commands.
- The client talks to the server over a transport (stdio is the most common). The main exchanges are listing tools and calling a tool.
- The course builds a server with the Python SDK (`@mcp.tool`, `@mcp.resource`, `@mcp.prompt`) and tests it with the inspector (`mcp dev mcp_server.py`).
- Its client wraps a `ClientSession` with `list_tools`, `call_tool`, `read_resource`, `list_prompts` and `get_prompt`.

## 8. Claude Code and computer use

- `/init` scans the project and writes `CLAUDE.md`, which exists at project, local and user scope.
- A good loop is to give context, ask for a plan without code, then implement. The TDD variant writes tests first.
- `claude mcp add <name> <command>` registers an MCP server that Claude Code starts with.
- Computer use is a set of tools that lets Claude drive a desktop through screenshots and input actions.

## 9. Agents and workflows

- A workflow is a predefined sequence of calls. An agent gets a goal and tools and makes its own plan.
- Prefer workflows. They are more accurate and far easier to test. Reach for an agent only when the tasks cannot be known in advance.
- Chaining splits a task into steps (draft, then a focused revision). Routing classifies the input and sends it to one specialised pipeline. Parallelisation runs independent subtasks at once and aggregates them. Evaluator-optimiser loops a producer and a grader.
- Agents work best with a few general tools that combine well (bash, read, write, edit, glob, grep in Claude Code).
- Agents need to see the result of each action (read before writing, take a screenshot after clicking). Ask "how will Claude know this action worked?"

## See also

[[claude/building-with-the-claude-api/README|Course index]], [[course-vs-current-api]], [[workflows-vs-agents]], [[mcp-tools-vs-resources-vs-prompts]]

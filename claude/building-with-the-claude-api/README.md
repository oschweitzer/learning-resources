---
tags:
  - claude
  - claude-api
source: claude-academy
---

# Building with the Claude API

Obsidian revision notes and Anki cards for the free Anthropic Academy course [Building with the Claude API](https://academy.claude.com/courses/building-with-the-claude-api). The course has 67 lessons (about 9 hours), 8 quizzes and a final assessment. Code is in Python, with the official `anthropic` SDK.

Notes describe what the course teaches. The course was recorded for earlier models (its quizzes ask you to answer for Claude Haiku 4.5), so each note has a "Course vs current API" section when a request shape has changed since. The full list is in [[course-vs-current-api]].

Note statuses (frontmatter `status`): `to-review`, `seen`, `mastered`.

## Start here

- [[cheat-sheet]] summarises the whole course on one page.
- [[course-vs-current-api]] lists what to write differently today (sampling, prefill, thinking, forced tool use, tool versions).
- Anki deck: [`anki/claude-api.tsv`](anki/claude-api.tsv), 206 cards (see [`anki/README.md`](anki/README.md)).

## Sections, tags and notes

| # | Section | Lessons | Tag | Notes |
| --- | --- | --- | --- | --- |
| 1 | Accessing Claude with the API | 8 | `api-access` | [[api-request-lifecycle]], [[messages-and-conversations]], [[system-prompts-and-temperature]], [[response-streaming]], [[prefill-and-stop-sequences]] |
| 2 | Prompt evaluation | 6 | `prompt-eval` | [[prompt-evaluation-workflow]], [[eval-grading]] |
| 3 | Prompt engineering techniques | 5 | `prompt-engineering` | [[prompt-engineering-basics]], [[xml-tags-and-examples]] |
| 4 | Tool use with Claude | 12 | `tool-use` | [[tool-use-basics]], [[tool-schemas]], [[tool-use-loop]], [[fine-grained-tool-calling]], [[built-in-tools]] |
| 5 | RAG and agentic search | 7 | `rag` | [[rag-basics]], [[rag-chunking-and-embeddings]], [[rag-bm25-hybrid-search]] |
| 6 | Features of Claude | 8 | `features` | [[extended-thinking]], [[images-and-pdfs]], [[citations]], [[prompt-caching]], [[code-execution-and-files-api]] |
| 7 | Model Context Protocol | 10 | `mcp` | [[mcp-overview]], [[mcp-server-tools-and-inspector]], [[mcp-client-implementation]], [[mcp-resources]], [[mcp-prompts]] |
| 8 | Anthropic apps, Claude Code and computer use | 4 | `claude-code` | [[claude-code-and-computer-use]] |
| 9 | Agents and workflows | 7 | `agents` | [[workflow-patterns]], [[agents-and-tools]] |

In Obsidian, filter by tag: `#tool-use`, `#rag`, `#mcp`, and so on. Cards that describe the current API rather than the course carry the `drift` tag.

## Comparisons (`comparisons/`)

| Note | Question it answers |
| --- | --- |
| [[streaming-vs-standard-responses]] | When to stream a response |
| [[code-vs-model-vs-human-graders]] | Three ways to grade an eval |
| [[output-guidelines-vs-process-steps]] | Two ways of being specific in a prompt |
| [[one-shot-vs-multi-shot]] | How many examples to give |
| [[custom-tools-vs-built-in-tools]] | Your own tools vs the text editor and web search |
| [[default-vs-fine-grained-tool-streaming]] | Buffered vs eager tool input streaming |
| [[prompt-stuffing-vs-rag]] | Whole document in the prompt vs retrieval |
| [[size-vs-structure-vs-semantic-chunking]] | Chunking strategies |
| [[semantic-vs-lexical-search]] | Embeddings vs BM25, and why to combine them |
| [[base64-vs-files-api]] | Two ways to send files |
| [[mcp-tools-vs-resources-vs-prompts]] | The three MCP primitives |
| [[chaining-vs-routing-vs-parallelisation]] | Workflow patterns |
| [[workflows-vs-agents]] | When an agent is worth it |
| [[course-vs-current-api]] | What changed since the course was recorded |

## Revision plan (proposal)

1. Follow the sections in order, since each one builds on the previous (requests, then evals, then prompting, then tools, and so on).
2. For each note, read it, answer its Anki cards from memory, then move the status from `to-review` to `seen`.
3. Run the course code yourself for sections 1, 4 and 7 (requests, the tool loop, an MCP server and client). Write it against the current API using [[course-vs-current-api]].
4. Take each section quiz on the Academy site (70% to pass), then the final assessment.
5. Daily Anki session. Re-importing the TSV never creates duplicates thanks to stable GUIDs.

## Known gaps

- The quiz and final assessment questions load through JavaScript and could not be read. No card comes from them.
- Computer use only gets an overview in the course, so its note stays short.
- A few figures in the course look slightly off (an average of 7.66 for 23/3, a cosine similarity of 0.398 that the shown vectors do not give). The notes keep the course figures.

---
tags:
  - claude
  - claude-api
  - agents
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - agents-and-tools
  - environment-inspection
  - workflows-vs-agents
---

# Agents and tools

## What it is for

An agent gets a goal and a set of tools and works out on its own how to combine them. Agents fit when you do not know the steps in advance or what tasks users will bring. You build one agent and it handles many problems, at the cost of reliability and spend compared with workflows.

## Key concepts

- With three datetime tools (`get_current_datetime`, `add_duration_to_datetime`, `set_reminder`), Claude answers "What's the time?" with one call, "What day is it in 11 days?" by chaining two, and a gym reminder by using all three.
- Claude also notices missing information. For "When does my 90-day warranty expire?" it asks for the purchase date first.
- Tools should be reasonably abstract, not hyper-specialised. Claude Code has `bash`, `read`, `write`, `edit`, `glob` and `grep`, and no "refactor code" or "install dependencies" tool. It builds those tasks from the basic tools, which covers cases its developers never planned.
- Give tools that combine well. A social media video agent could have `bash` (for FFmpeg), `generate_image`, `text_to_speech` and `post_media`, which allows both a straight run and an interactive one (show a sample image, wait for approval, continue).
- Environment inspection means Claude must be able to see the result of each action, because it works blind otherwise. Computer use returns a screenshot after every click or keystroke.
- Read before writing. Claude reads a file before editing it so the change does not break existing code.
- System prompts can tell the agent how to check its work. For a video agent, run whisper.cpp to get timestamped captions, extract frames with FFmpeg, and compare against the requirements.
- Inspection improves progress tracking, error handling, quality checks and adaptation. The design question is "How will Claude know if this action worked?"
- The course recommendation is to build workflows wherever possible and use agents only when truly required. Users want a product that works consistently, not a fancy agent.

## Course vs current API (November 2026)

- Anthropic's current guidance picks the simplest tier first (single call, then workflow, then agent) and builds an agent only when the task is complex, valuable, viable and errors are recoverable.
- Ways to run an agent today are a manual tool loop on the Messages API, the SDK Tool Runner (`client.beta.messages.tool_runner`), Claude Managed Agents (beta, Anthropic hosts the loop and a sandbox) and the Claude Agent SDK (`claude-agent-sdk`, Claude Code packaged as a library).

## Pitfalls

- Building narrow tools for each foreseen task. Generic, combinable tools let the agent handle unplanned requests.
- Giving actions without a way to observe their effect. Add a read, a screenshot or a response check after each action.
- Reaching for an agent when the steps are known. A workflow is more accurate, easier to test and more predictable.

## See also

[[workflow-patterns]], [[workflows-vs-agents]], [[claude-code-and-computer-use]]

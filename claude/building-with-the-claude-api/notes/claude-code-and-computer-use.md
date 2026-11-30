---
tags:
  - claude
  - claude-api
  - claude-code
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - anthropic-apps
  - claude-code-setup
  - claude-code-in-action
  - enhancements-with-mcp-servers
---

# Claude Code and computer use

## What it is for

The course uses two Anthropic apps as case studies of agents. Claude Code is a terminal-based coding assistant. Computer use is a set of tools that lets Claude operate a full desktop (browse websites, use desktop apps, navigate visual interfaces). Both show tool integration, multi-step execution, interaction with an environment and autonomous problem solving.

## Key concepts

- Claude Code can search, read and edit files, run terminal commands, search the web and fetch docs, and connect MCP servers for extra tools.
- It runs on macOS, Windows (native or WSL) and Linux. You install it with step 1 of the quickstart, then run `claude` and log in. The Claude desktop app also includes it in its Code tab on Pro, Max, Ultra, Team or Enterprise plans.
- `/init` scans the codebase (structure, dependencies, style, architecture) and writes `CLAUDE.md`, which is added as context to every later conversation. You can pass directions to `/init` about what to focus on.
- There are three `CLAUDE.md` scopes. Project is shared with the team, local holds personal notes kept out of git, and user applies across all your projects.
- To add a note, ask Claude to put it in `CLAUDE.md`, or open the file with `/memory`. `/clear` wipes the conversation history.
- The recommended workflow has three steps. Feed context (ask Claude to read the relevant files), ask for a plan with no code yet, then ask for the implementation.
- The test-driven variant is to feed context, ask for test cases, have Claude write the chosen tests, then have it write code until they pass. Clear success criteria give better code.
- Claude Code has a built-in MCP client. `claude mcp add [server-name] [command]` registers a server (for example `claude mcp add documents uv run main.py`), and Claude Code connects to it at start-up.
- Example MCP servers named by the course are sentry-mcp (find and fix Sentry bugs), playwright-mcp (browser automation), figma-context-mcp (Figma designs), mcp-atlassian (Confluence and Jira), firecrawl-mcp-server (web scraping) and slack-mcp (post or reply in threads).
- Combining servers matches your process, for example Sentry for production errors, Jira for requirements and Slack to tell the team the work is done.

## Course vs current API (November 2026)

- On the Claude API, computer use with Claude Opus 5.5 or Sonnet 5.5 goes through the `computer_toolset_20260801` tool. The older `computer_20251124` returns a 400 error with those models.

## Pitfalls

- Asking Claude Code to implement straight away. Context first, then a plan, then code gives better results.
- Treating it as a code generator only. The course frames it as a teammate across the whole project (setup, git commits, tests, dependencies).
- Mixing up the CLAUDE.md scopes. Personal notes belong in the local file, not the shared project one.

## See also

[[agents-and-tools]], [[mcp-overview]], [[workflows-vs-agents]]

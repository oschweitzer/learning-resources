---
tags:
  - claude
  - claude-api
  - agents
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - agents-and-workflows
  - workflows-vs-agents
---

# Workflows vs agents

|  | Workflow | Agent |
| --- | --- | --- |
| Definition | Predefined series of calls to Claude | Goal plus a set of basic tools, Claude makes the plan |
| When | You can picture the steps, or the UX limits users to set tasks | You do not know what tasks or parameters will arrive |
| Accuracy | Higher, Claude focuses on one subtask at a time | Lower task completion rate |
| Testing | Far easier, every step is known | Hard to instrument, test and evaluate |
| Predictability | High | Low |
| Flexibility | Low, dedicated to specific tasks | High, combines tools in unexpected ways and handles novel cases |
| User experience | Constrained, needs exact inputs | Flexible, can ask the user for more input |
| Upfront work | More planning and design | Build once, reuse on many problems |

## Decision rule

- Default to a workflow. Use an agent only when it is truly required, because users care about a product that works consistently.
- Unpredictable, varied requests that need creative problem solving -> agent.

## Course vs current API (November 2026)

- Anthropic's current guidance adds a tier below workflows. Start with a single call, then a workflow, then an agent, and build an agent only when the task is complex, valuable, viable and errors are recoverable.

## See also

[[workflow-patterns]], [[agents-and-tools]], [[chaining-vs-routing-vs-parallelisation]]

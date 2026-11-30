---
tags:
  - claude
  - claude-api
  - agents
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - agents-and-workflows
  - parallelization-workflows
  - chaining-workflows
  - routing-workflows
---

# Workflow patterns

## What it is for

Workflows and agents both handle tasks Claude cannot finish in one request. A workflow is a predetermined series of calls to Claude written in your code. Use one when you can picture the exact steps, or when your app's UX limits users to a set of tasks. The course gives four repeatable recipes: evaluator-optimizer, parallelisation, chaining and routing. Naming a pattern does nothing by itself, you still write the code.

## Key concepts

### Evaluator-optimizer

- Example is image to CAD. Claude describes a metal part from an image, models it with the CadQuery library, a rendering is produced, then Claude grades the rendering against the original and fixes issues. The output is a STEP file (a 3D model standard).
- A producer creates the output and a grader checks it against criteria. If the grader rejects it, feedback goes back to the producer and the loop repeats until the grader accepts.

### Parallelisation

- Example is a material designer. Instead of one prompt choosing between metal, polymer, ceramic, composite, elastomer and wood, the same image goes to Claude in several simultaneous requests, each with the criteria for one material. A final aggregation call compares the analyses and recommends a material.
- The pattern is to split one task into sub-tasks, run them in parallel, then aggregate. Sub-tasks do not have to be identical, each can have its own prompt, tools or criteria.
- Benefits named are focused attention, prompts you can tune one at a time, easy scaling (one more material is one more request) and more consistent results.
- Use it when a decision breaks down into independent evaluations.

### Chaining

- A large task is split into sequential sub-tasks that build on each other. Example is a social media video tool (find trending topics, pick one, research it, write a script, make the video with an avatar and text-to-speech, post it).
- Benefits are smaller non-parallelisable steps, optional non-LLM processing between steps, and keeping Claude focused on one thing.
- For long prompts with many constraints that Claude keeps breaking (no AI authorship mention, no emojis, professional tone), accept an imperfect first draft, then send a second request that only revises the draft against those rules.

### Routing

- Different request types need different handling. A first Claude call classifies the input into predefined categories (educational, entertainment, comedy, personal vlog, reviews, storytelling), then the input goes to the one pipeline built for that category.
- Each pipeline can have its own prompts, tools or workflow. Input goes to one pipeline only, never all of them.
- Use it when requests are diverse, the categories are clear, Claude can classify reliably and specialised handling is worth the extra routing call. Typical cases are customer service bots and content generation.

## Prompt (as shown in the course)

```text
Categorize the topic of a video into one of the listed categories:
<topic>Python functions</topic>
<categories>
- Educational
- Entertainment
- Comedy
- Personal vlog
- Reviews
- Storytelling
</categories>
```

## Pitfalls

- Cramming every criterion into one huge prompt. Claude juggles too many considerations and results suffer, which is what parallelisation and chaining fix.
- Confusing routing with parallelisation. Routing sends the input to one pipeline, parallelisation sends it to all branches and aggregates.
- Parallelising steps that depend on each other. Dependent steps call for chaining.

## See also

[[agents-and-tools]], [[workflows-vs-agents]], [[chaining-vs-routing-vs-parallelisation]]

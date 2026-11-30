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
  - parallelization-workflows
  - chaining-workflows
  - routing-workflows
---

# Chaining vs routing vs parallelisation (and evaluator-optimizer)

|  | Chaining | Routing | Parallelisation | Evaluator-optimizer |
| --- | --- | --- | --- | --- |
| Shape | Sequential steps, each builds on the last | Classify, then one specialised pipeline | Same input to several branches at once, then aggregate | Produce, grade, feed back, repeat |
| Calls per input | One per step | Router call plus one pipeline | One per branch plus an aggregation call | Loops until the grader accepts |
| Steps depend on each other | Yes | Pipeline depends on the category | No, branches are independent | Each round depends on the feedback |
| Course example | Trending topic -> research -> script -> video -> post | Video topic -> educational or entertainment script | Part image -> one evaluation per material -> recommendation | Image -> CadQuery model -> render -> grade |
| Fixes | Long prompts where constraints get ignored | One generic prompt for very different requests | One prompt juggling many criteria | Outputs that need checking against a reference |

## Decision rule

- Steps must happen in order or need non-LLM processing in between -> chaining.
- Requests fall into distinct categories needing different handling -> routing.
- A decision splits into independent evaluations -> parallelisation.
- Output can be graded and improved against criteria -> evaluator-optimizer.

## See also

[[workflow-patterns]], [[workflows-vs-agents]], [[agents-and-tools]]

---
tags:
  - claude
  - claude-api
  - prompt-eval
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - model-based-grading
  - code-based-grading
---

# Code vs model vs human graders

Which grader to use for each eval criterion.

|  | Code grader | Model grader | Human grader |
| --- | --- | --- | --- |
| How it works | Programmatic check in your own code | A second API call judges the output | A person reviews the output |
| Flexibility | Low, only what code can test | Very high | Highest |
| Speed and effort | Runs in your code, no extra API call | One extra API call per output | Slow and tedious |
| Consistency | A parse either succeeds or fails | Somewhat capricious, still a usable baseline | Not discussed in the course |
| Typical criteria | Length, required or banned words, JSON, Python or regex syntax, readability | Quality, instruction following, completeness, helpfulness, safety | General quality, comprehensiveness, depth, conciseness, relevance |
| Can compare two outputs | Not mentioned in the course | Yes | Yes |
| Course example | `validate_json`, `validate_python`, `validate_regex` (10 or 0) | `grade_by_model` returning strengths, weaknesses, reasoning, score | Not implemented |

## Decision rule

- If a parser or a rule can decide it (format, syntax, length, keywords), use a code grader.
- If it needs judgement (does it solve the task, is it helpful or safe), use a model grader, and ask it for strengths, weaknesses and reasoning before the score.
- Use human graders when nothing automated captures the quality you care about and the volume is small.
- Combine graders when criteria mix. The course averages the model score and the syntax score.

## See also

[[eval-grading]], [[prompt-evaluation-workflow]]

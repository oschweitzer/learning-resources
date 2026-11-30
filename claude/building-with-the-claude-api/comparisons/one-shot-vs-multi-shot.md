---
tags:
  - claude
  - claude-api
  - comparison
  - prompt-engineering
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - providing-examples
---

# One-shot vs multi-shot prompting

How many input and output examples to put in the prompt.

|  | One-shot | Multi-shot |
| --- | --- | --- |
| Examples | A single sample input with its ideal output | Several sample pairs |
| Purpose | Establish a pattern or format | Cover different scenarios and edge cases |
| Typical use | One clear output format or tone to copy | Sarcasm plus plain cases, several kinds of valid answer |
| Structure | `<sample_input>` and `<ideal_output>` tags | Same tags, repeated per example |
| Where examples come from | The best-scoring output of an evaluation | The best-scoring outputs, one per failure case |

## Decision rule

- One pattern to copy, few edge cases, one-shot.
- Several edge cases or several valid answer types, multi-shot.
- In both cases, say why each output is ideal and target your most common failures.

## See also

[[xml-tags-and-examples]], [[prompt-engineering-basics]]

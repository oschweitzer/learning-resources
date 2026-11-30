---
tags:
  - claude
  - claude-api
  - prompt-engineering
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - structure-with-xml-tags
  - providing-examples
---

# XML tags and examples

## What it is for

Two techniques for complex prompts. XML tags mark where each piece of content starts and ends, so Claude can tell instructions from data. Examples show Claude what a good answer looks like, which covers requirements that are hard to describe in words.

## Key concepts

- Without clear boundaries, Claude can struggle to separate your instructions from the data you paste in (the course uses 20 pages of sales records).
- Wrapping the data in tags such as `<sales_records>...</sales_records>` gives clear delimiters.
- In a debugging prompt, putting the code in `<my_code>` and the documentation in `<docs>` stops the two from blurring together.
- Tag names are not official. You invent them, and descriptive names work better (`<sales_records>` beats `<data>`, `<athlete_information>` clearly marks user details).
- Tags help most with large context, mixed content types (code, docs, data), strict boundaries, and prompts that interpolate several variables. Gains on short, simple prompts are small.
- Providing examples is called one-shot (one example) or multi-shot (several examples) prompting. Each example is a sample input with its ideal output.
- The course example is tweet sentiment. A sarcastic tweet such as "Oh yeah, I really needed a flight delay tonight! Excellent!" should be labelled Negative, and an example teaches that.
- Examples are wrapped in tags such as `<sample_input>` and `<ideal_output>`.
- Examples are most useful for corner cases, complex output formats (a specific JSON shape), a precise style or tone, and ambiguous inputs.
- Good examples come from your evaluations. Pick the highest-scoring outputs (10 out of 10 if you have them) and reuse those input and output pairs.
- Explain why an example is ideal (well structured, detailed foods and quantities, fits the goals and restrictions) so Claude learns the reasoning, not only the format.
- Say explicitly what you are showing, for example "Here is an example input with an ideal response".
- Target examples at your most common failure cases and keep them relevant to the task.

## Code (Python SDK)

The structured prompt shown in the course:

```text
<athlete_information>
- Height: 6'2"
- Weight: 180 lbs
- Goal: Build muscle
- Dietary restrictions: Vegetarian
</athlete_information>

Generate a meal plan based on the athlete information above.
```

The course uses imperial units here (about 188 cm and 82 kg).

An example block in the same spirit:

```text
Here is an example input with an ideal response:
<sample_input>Oh yeah, I really needed a flight delay tonight! Excellent!</sample_input>
<ideal_output>Negative</ideal_output>
This output is ideal because the tweet is sarcastic.
```

## Pitfalls

- Generic tag names like `<data>` that say nothing about the content.
- Pasting large data with no delimiters, so Claude mixes it up with the instructions.
- Giving an example pair without saying why the output is good.
- Picking random examples instead of the best-scoring outputs from an evaluation.
- Using one example when the task has several different edge cases (use multi-shot).

## See also

[[prompt-engineering-basics]], [[one-shot-vs-multi-shot]], [[output-guidelines-vs-process-steps]]

---
tags:
  - claude
  - claude-api
  - prompt-engineering
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - prompt-engineering
  - being-clear-and-direct
  - being-specific
---

# Prompt engineering basics

## What it is for

Prompt engineering is the work of taking a prompt you already have and improving it so the outputs are more reliable and of higher quality. The course treats it as a measured loop, not guesswork. Every change is checked against an evaluation score.

## Key concepts

- The improvement cycle has five steps. Set a goal, write an initial prompt, evaluate it, apply a technique, then re-evaluate. Steps 4 and 5 repeat until the result is good enough.
- Change one thing at a time, measure its impact, and keep what works.
- The worked example is a one-day meal plan for an athlete, driven by height, weight, goal and dietary restrictions.
- The baseline prompt is deliberately naive ("What should this person eat?") so there is something to measure against. A low first score is normal.
- Extra grading criteria can be passed to the evaluator. In the example these were a daily calorie total, a macronutrient breakdown, and meals with exact foods, portions and timing.
- Being clear means simple language, saying exactly what you want, and opening with a plain statement of the task. The first line of a prompt matters most.
- Being direct means writing instructions rather than questions, starting with an action verb such as Write, Create or Generate.
- The rewritten opening line was "Generate a one-day meal plan for an athlete that meets their dietary restrictions." It names the action, the output and the constraints.
- Being specific means adding guidelines so Claude has a clear target. Without them, a "short story" could be 200 or 2,000 words, with one character or five.
- There are two kinds of guidelines. Output quality guidelines control length, structure and format, attributes to include, and tone. Process steps tell Claude which steps to work through before answering.
- Output guidelines belong in almost every prompt. Process steps suit troubleshooting, decision-making, critical thinking, and any task where several angles should be considered.
- Professional prompts often combine both. See [[output-guidelines-vs-process-steps]].

## Code (Python SDK)

The course's evaluator helper (a course notebook class, not part of the SDK):

```python
evaluator = PromptEvaluator(max_concurrent_tasks=5)

dataset = evaluator.generate_dataset(
    task_description="Write a compact, concise 1 day meal plan for a single athlete",
    prompt_inputs_spec={
        "height": "Athlete's height in cm",
        "weight": "Athlete's weight in kg",
        "goal": "Goal of the athlete",
        "restrictions": "Dietary restrictions of the athlete",
    },
    output_file="dataset.json",
    num_cases=3,
)

results = evaluator.run_evaluation(
    run_prompt_function=run_prompt,
    dataset_file="dataset.json",
    extra_criteria="The output should include a daily caloric total, ...",
)
```

The guidelines block that doubled the score, in spirit:

```text
Guidelines:
1. Include accurate daily calorie amount
2. Show protein, fat, and carb amounts
3. Specify when to eat each meal
4. Use only foods that fit restrictions
5. List all portion sizes in grams
6. Keep budget-friendly if mentioned
```

## Numbers and limits

- Start `max_concurrent_tasks` low (around 3) to avoid rate limit errors, then raise it if your quota allows. The code sample itself uses 5.
- Use 2 to 3 test cases while iterating, more for final validation.
- Each evaluation gives a score out of 10 and an HTML report with the grader's reasoning per test case.
- Score progression in the meal plan example was 2.32 (naive prompt), then 3.92 (clear and direct first line), then 7.86 (specific guidelines added).

## Pitfalls

- Opening with a question ("What should this person eat?") instead of an instruction.
- Vague wording that forces Claude to guess the task.
- Changing several things at once, so you cannot tell which one helped.
- Running large datasets during early iteration, which is slow and hits rate limits.
- Skipping output guidelines and getting inconsistent length or format.

## See also

[[xml-tags-and-examples]], [[output-guidelines-vs-process-steps]], [[one-shot-vs-multi-shot]]

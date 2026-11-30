---
tags:
  - claude
  - claude-api
  - prompt-eval
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - model-based-grading
  - code-based-grading
---

# Eval grading (model and code graders)

## What it is for

Turning each output of an eval run into a number, so the average score of a prompt version tracks real quality.

## Key concepts

- A grader takes an output and returns measurable feedback, usually a score from 1 to 10 (10 is high quality).
- There are three kinds of grader. Code graders run programmatic checks, model graders send the output to another API call for judgement, and human graders give the most flexibility but are slow and tedious.
- Code graders fit checks such as output length, presence or absence of words, JSON, Python or regex syntax, and readability scores. The only requirement is a usable numeric signal.
- Model graders fit response quality, instruction following, completeness, helpfulness and safety.
- Human graders fit general quality, comprehensiveness, depth, conciseness and relevance.
- Model and human graders can also compare two versions of an output.
- Define the criteria before building a grader. For the code-writing prompt there are three. Format (only Python, JSON or regex, no explanation) and valid syntax go to a code grader. Task following (does it solve the task accurately) needs judgement, so it goes to a model grader.
- The model grader prompt casts Claude as an expert code reviewer, passes the task and the solution, and asks for JSON with `strengths` (1 to 3), `weaknesses` (1 to 3), `reasoning` and `score` (1 to 10). It uses prefill and a stop sequence to get clean JSON.
- Asking for strengths, weaknesses and reasoning matters. Without them, the course says, models tend to give middling scores around 6.
- Model graders can be somewhat capricious but still give a consistent baseline to measure improvement.
- `run_eval` now computes the mean score with `statistics.mean` and prints it.
- The code grader tries to parse the output with `json.loads`, `ast.parse` or `re.compile`. It returns 10 on success and 0 on failure.
- Each test case needs a `format` field (`json`, `python` or `regex`) so the grader knows which validator to use. Update the dataset generation prompt so this field appears automatically.
- To make outputs parseable, the prompt says to answer only with Python, JSON or a plain regex, with no comments or explanation. The course also prefills ```` ```code ```` and stops at ```` ``` ````, so Claude writes raw code without you naming the language in advance.
- The final score averages the model score and the syntax score, which weights content and technical correctness equally. You can change the weights for your use case.

## Code (Python SDK)

```python
import ast, json, re

def validate_json(text):
    try:
        json.loads(text.strip())
        return 10
    except json.JSONDecodeError:
        return 0

def validate_python(text):
    try:
        ast.parse(text.strip())
        return 10
    except SyntaxError:
        return 0

def validate_regex(text):
    try:
        re.compile(text.strip())
        return 10
    except re.error:
        return 0

def grade_syntax(output, test_case):
    if test_case["format"] == "json":
        return validate_json(output)
    if test_case["format"] == "python":
        return validate_python(output)
    return validate_regex(output)

# inside run_test_case
model_score = grade_by_model(test_case, output)["score"]
syntax_score = grade_syntax(output, test_case)
score = (model_score + syntax_score) / 2
```

## Numbers and limits

- Scores run from 1 to 10.
- Model grader asks for 1 to 3 strengths and 1 to 3 weaknesses.
- Without reasoning, model graders drift to about 6.
- Code validators return 10 (parses) or 0 (fails).
- Model and syntax scores are combined 50/50.

## Course vs current API (November 2026)

- The grader's JSON and the ```` ```code ```` trick both use assistant prefill, which returns 400 on Claude 4.6 and later. Use structured outputs (`output_config: {format: {...}}` or `client.messages.parse()`) to get the grader's JSON object.
- `temperature` in the shared `chat` helper is rejected on recent models, so drop it from the params.

## Pitfalls

- Asking a model grader for a bare score. It drifts to the middle.
- Using a model grader for syntax, when a parser can check it directly.
- Forgetting the `format` field, so the code grader picks the wrong validator (the fallback is regex).
- Treating the baseline score as good or bad in itself. Only the change matters.

## See also

[[code-vs-model-vs-human-graders]], [[prompt-evaluation-workflow]], [[prefill-and-stop-sequences]]

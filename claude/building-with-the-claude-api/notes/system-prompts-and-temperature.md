---
tags:
  - claude
  - claude-api
  - api-access
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - system-prompts
  - temperature
---

# System prompts and temperature

## What it is for

Two levers on a request. The system prompt shapes the role, tone and approach of the answer. Temperature changes how random the choice of each next token is.

## Key concepts

### System prompts

- A system prompt is a plain string passed as the `system` argument of `messages.create`, separate from the messages list.
- It guides how Claude responds, makes Claude answer the way someone in the given role would, and keeps it on task.
- The course example is a patient maths tutor for "solve 5x + 2 = 3". The tutor should give hints first, guide step by step and show similar worked examples, not hand over the answer or suggest a calculator.
- Without a system prompt Claude gives the full solution straight away. With the tutor prompt it asks a guiding question about the first step instead.
- The API does not accept `system=None`, so the course's `chat` helper adds the key only when a system prompt is given.

### Temperature

- Generation has three steps. Tokenisation splits the input, prediction gives each candidate next token a probability, and sampling picks one.
- Temperature is a number between 0 and 1 that reshapes those probabilities. The course calls it a creativity dial.
- Near 0, Claude almost always picks the most likely token, so output is close to deterministic. Near 1, probability spreads across more candidates and output varies more.
- Low temperature (0.0 to 0.3) suits factual answers, coding help, data extraction and content moderation.
- Medium temperature (0.4 to 0.7) suits summarisation, educational content, problem-solving and creative writing with constraints.
- High temperature (0.8 to 1.0) suits brainstorming, creative writing, marketing content and jokes.
- Temperature shifts probabilities but guarantees nothing. Even at high values Claude may give similar answers.
- The course uses 1.0 as the default in its `chat` helper.

## Code (Python SDK)

```python
def chat(messages, system=None, temperature=1.0):
    params = {
        "model": model,
        "max_tokens": 1000,
        "messages": messages,
        "temperature": temperature,
    }
    if system:  # the API rejects system=None
        params["system"] = system
    message = client.messages.create(**params)
    return message.content[0].text

system = """
You are a patient math tutor.
Do not directly answer a student's questions.
Guide them to a solution step by step.
"""
answer = chat(messages, system=system, temperature=0.0)
```

## Numbers and limits

- Temperature range taught is 0 to 1, default 1.0.
- Bands are low 0.0 to 0.3, medium 0.4 to 0.7, high 0.8 to 1.0.
- At temperature 0.0, the top token gets 100% probability in the course demo.

## Course vs current API (November 2026)

- `temperature`, `top_p` and `top_k` are rejected with a 400 error on recent models (Opus 4.7 and later, Sonnet 5, Fable) and on every model from API version `2026-10-21`. The lesson already warns that Claude 4.7+ errors on any non-default temperature and that newer SDK versions drop the argument.
- On current models, steer variety and style through the prompt instead. The lesson also points to the separate effort setting, which today is `output_config: {effort: low|medium|high|xhigh|max}` (alongside `thinking: {type: "adaptive"}` for extended thinking).
- The `system` parameter itself is unchanged.

## Pitfalls

- Passing `system=None` explicitly. Omit the key instead.
- Expecting temperature 1.0 to always give different answers, or 0.0 to fix quality problems.
- Copying the course's `temperature=...` code onto a current model, which returns 400.

## See also

[[messages-and-conversations]], [[api-request-lifecycle]], [[prompt-engineering-basics]], [[course-vs-current-api]]

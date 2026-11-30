---
tags:
  - claude
  - claude-api
  - tool-use
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - introducing-tool-use
  - project-overview
  - tool-functions
---

# Tool use basics

## What it is for

By default Claude only knows its training data. It has no access to current events, live data or external systems. Tool use gives Claude a structured way to ask your application for fresh information or to trigger an action, then answer with the result.

## Key concepts

- Without tools, a question like "What's the weather in San Francisco?" gets an apology because Claude has no live weather data.
- The flow is four messages. Your server sends the question plus instructions on how to get extra data. Claude replies with a tool request. Your server runs code against an API or database. You send the data back and Claude writes the final answer.
- Claude never runs your code. It asks, your application executes, and you return the result.
- Benefits listed by the course are real-time information, connection to databases, APIs and services, answers based on the latest data, and a structured way for Claude to say what it needs.
- The course project is a reminder assistant ("Set a reminder for my doctor's appointment. It's a week from Thursday").
- Claude has three gaps for that task. It may know the date but not the exact time, it is not reliable at date arithmetic over many days, and it has no way to set a reminder.
- One tool closes each gap: `get_current_datetime`, `add_duration_to_datetime` and `set_reminder`. They are built one at a time, simplest first.
- The guiding principle is to extend the model with tools when it has a limitation, rather than trying to work around the limitation in the prompt.
- A tool function is a plain Python function that runs when Claude decides it needs it.
- Good tool functions have descriptive names for the function and its parameters, validate their inputs, and raise errors with meaningful messages.
- Claude sees error messages and can retry with corrected arguments. "Location cannot be empty" can prompt a second call with a valid location.

## Code (Python SDK)

```python
from datetime import datetime

def get_current_datetime(date_format="%Y-%m-%d %H:%M:%S"):
    if not date_format:
        raise ValueError("date_format cannot be empty")
    return datetime.now().strftime(date_format)

get_current_datetime()        # "2024-01-15 14:30:25"
get_current_datetime("%H:%M") # "14:30"
```

## Pitfalls

- Expecting Claude to know the current time or to add 103 days reliably without a tool.
- Vague function or parameter names, which make the schema harder for Claude to use.
- Silent failures or generic errors. Claude cannot correct a call if the message does not say what was wrong.

## See also

[[tool-schemas]], [[tool-use-loop]], [[custom-tools-vs-built-in-tools]]

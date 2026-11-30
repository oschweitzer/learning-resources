---
tags:
  - claude
  - claude-api
  - features
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - code-execution-and-the-files-api
---

# Code execution and the Files API

## What it is for

The Files API uploads a file once and lets you reference it by ID instead of sending base64 data in every message. The code execution tool lets Claude write and run Python on Anthropic's side. Together they let Claude analyse your data files and hand back results such as plots.

## Key concepts

- With the Files API you upload a file in a separate call, get back a metadata object with a unique file ID, then reference that ID in later messages. It suits files you reuse several times or large files that are awkward to inline. Images, PDFs and text files are the course examples.
- Code execution is a server tool. You do not implement it, you only include its predefined schema in `tools`.
- Claude runs Python in an isolated Docker container with no network access, so it cannot call external APIs.
- Claude can run code several times in one conversation and interprets the results in its final answer.
- Because the container has no network, the Files API is the way data gets in and out. Upload the file, add a `container_upload` block with the file ID, ask for the analysis, and Claude writes and runs code, possibly producing files.
- The response can hold text blocks (analysis), server tool use blocks (the code Claude ran) and code execution tool result blocks (the output).
- Generated files stay in the container. Find blocks of type `bash_code_execution_output`, which carry file IDs, and download them.
- The course example is a streaming service churn analysis on `streaming.csv`. It suggests the same pattern for image processing, document parsing, maths and modelling, and formatted reports.

## Code (Python SDK)

```python
file_metadata = upload("streaming.csv")    # course helper around the Files API

messages = []
add_user_message(messages, [
    {"type": "text", "text": "Run a detailed analysis to find the main churn "
                             "drivers. Include at least one detailed plot."},
    {"type": "container_upload", "file_id": file_metadata.id},
])

chat(messages, tools=[{"type": "code_execution_20250825", "name": "code_execution"}])

download_file("file_id_from_response")     # file ID from a bash_code_execution_output block
```

## Course vs current API (November 2026)

- The Files API is out of beta. Upload with `client.files.upload(...)`, no beta header needed.
- Document and image blocks can reference an upload with a source of `{"type": "file", "file_id": ...}`.
- The current code execution tool version is `code_execution_20260521` (the course uses `code_execution_20250825`). Its result block is `bash_code_execution_tool_result`.

## Pitfalls

- Asking the code to fetch data from a URL. The container has no network, so upload the file.
- Looking for the plot in a text block. Generated files come back as file IDs that you download.
- Re-sending the same large file as base64 on every turn when an uploaded file ID would do.
- Reusing an old tool version string from the course without checking the current one.

## See also

[[images-and-pdfs]], [[base64-vs-files-api]], [[course-vs-current-api]]

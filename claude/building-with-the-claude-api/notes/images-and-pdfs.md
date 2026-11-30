---
tags:
  - claude
  - claude-api
  - features
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - image-support
  - pdf-support
---

# Images and PDFs

## What it is for

Claude can read images (describe, compare, count objects, analyse) and PDF files (text, embedded images and charts, tables and the links between their data, structure and formatting). Both go in the user message as a content block placed before the text question.

## Key concepts

- An image is sent as an `image` block with a `base64` source (or a URL), a media type such as `image/png` and the encoded data.
- The exchange is a normal conversation. One user message holds an image block and a text block, and Claude replies with text.
- Prompt engineering applies to images just as it does to text. A bare question gave a wrong marble count (13 instead of 12).
- The course gives three fixes. Write detailed guidelines and analysis steps, add one-shot or multi-shot examples, and split complex tasks into steps.
- The step-by-step marble prompt asks Claude to number each marble, then recount row by row from the bottom-left corner. That gave the right answer (12).
- The one-shot version shows a reference photo with its answer (11) before the target image. That also gave 12.
- The fire risk example analyses satellite images for an insurer instead of sending an inspector. The structured prompt identifies the main residence, estimates roof overhang in bands, checks wildfire fuel paths and canopy continuity, then rates the risk from 1 to 4 with one summary sentence per step.
- A PDF uses the same code as an image with four changes. Use the `.pdf` file, rename `image_bytes` to `file_bytes` (clarity only), set the block type to `document` and set the media type to `application/pdf`.

## Code (Python SDK)

```python
import base64

with open("earth.pdf", "rb") as f:
    file_bytes = base64.standard_b64encode(f.read()).decode("utf-8")

messages = []
add_user_message(messages, [
    {
        "type": "document",            # "image" for a picture
        "source": {
            "type": "base64",
            "media_type": "application/pdf",   # "image/png" for a picture
            "data": file_bytes,
        },
    },
    {"type": "text", "text": "Summarise the document in one sentence."},
])
chat(messages)
```

## Numbers and limits

Image limits as stated by the course (one slide is labelled as an older version, so check the docs):

- Up to 600 images per request across all messages, or 100 for models with a 200k-token context window.
- 10 MB per image, measured after base64 encoding.
- 8000 px maximum width or height for a single image, 2000 px when sending several.
- Image cost in tokens is ceil(width / 28) × ceil(height / 28).

The PDF lesson gives no size or page limits.

## Course vs current API (November 2026)

- PDFs still go in a base64 `document` block. Current limits are 32 MB per request and 600 pages (100 pages for 200k-context models).
- A file uploaded with the Files API can be referenced instead of base64 data, with a source of `{"type": "file", "file_id": ...}`. See [[code-execution-and-files-api]].

## Pitfalls

- Putting the image or PDF after the question. The course places it first.
- Forgetting to change both the block type and the media type when going from image to PDF.
- Asking a vague question ("give a fire risk score") instead of a step-by-step rubric.
- Large images cost many tokens. Check the dimension formula before sending full-resolution files.

## See also

[[citations]], [[code-execution-and-files-api]], [[base64-vs-files-api]], [[course-vs-current-api]]

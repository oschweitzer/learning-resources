---
tags:
  - claude
  - claude-api
  - features
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - image-support
  - pdf-support
  - code-execution-and-the-files-api
---

# Base64 vs Files API

Two ways to give Claude an image, a PDF or a data file.

|  | Base64 inline block | Files API |
| --- | --- | --- |
| How | Encode the bytes and put them in an `image` or `document` block | Upload once in a separate call, get a file ID |
| Sent with each request | The whole file every time | Only the file ID |
| Best for | One-off files | Files reused several times, larger files |
| Code execution | Not the path the course uses | Required way to get data into the container (`container_upload` block) |
| Output files | Not applicable | Files generated in the container are downloaded by ID |

## Decision rule

- Single question about a small image or PDF -> base64 block.
- Same file across many turns, or a large file -> upload with the Files API and reference the ID.
- Data for code execution -> Files API, because the container has no network access.

## See also

[[images-and-pdfs]], [[code-execution-and-files-api]]

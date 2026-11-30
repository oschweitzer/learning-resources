---
tags:
  - claude
  - claude-api
  - features
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - citations
---

# Citations

## What it is for

Citations link each claim in Claude's answer to the exact passage of the document it came from. Without them, users cannot tell whether an answer came from their document or from Claude's training data.

## Key concepts

- You turn citations on per document block by adding a `title` and `"citations": {"enabled": True}`.
- The title gives the document a readable name, which comes back in the citation data.
- The answer then comes back as structured data, with citations attached to the text.
- Each citation holds `cited_text` (the exact supporting text), `document_index` (which document, when several are sent), `document_title`, `start_page_number` and `end_page_number`.
- Citations also work on plain text. Use a `text` source with media type `text/plain`. Plain text citations give character positions instead of page numbers.
- The course suggests showing citations as numbered markers after each claim that reveal the source on hover, so users can check claims and read the context.
- Use citations when users must verify facts, when the source is authoritative, when transparency is central, or when users may want to explore around a fact. The course frames this as turning Claude from a black box into a research assistant that shows its working.

## Code (Python SDK)

```python
{
    "type": "document",
    "source": {
        "type": "base64",
        "media_type": "application/pdf",
        "data": file_bytes,
    },
    "title": "earth.pdf",
    "citations": {"enabled": True},
}
```

```python
{
    "type": "document",
    "source": {"type": "text", "media_type": "text/plain", "data": article_text},
    "title": "earth_article",
    "citations": {"enabled": True},
}
```

## Course vs current API (November 2026)

- Still enabled with `citations: {enabled: true}` on each document block.
- Citations cannot be combined with structured outputs (`output_config.format`).

## Pitfalls

- Enabling citations on only one of several documents. The flag is per document block.
- Expecting page numbers from a plain text source. You get character positions.
- Treating the answer as plain text. With citations on, it comes back as structured data that your code has to walk.

## See also

[[images-and-pdfs]], [[rag-basics]], [[course-vs-current-api]]

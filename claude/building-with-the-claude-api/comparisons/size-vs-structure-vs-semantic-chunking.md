---
tags:
  - claude
  - claude-api
  - rag
  - comparison
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - text-chunking-strategies
---

# Size vs structure vs semantic chunking

The four chunking strategies of the course, from simplest to most elaborate.

|  | Size-based | Sentence-based | Structure-based | Semantic-based |
| --- | --- | --- | --- | --- |
| Splits on | A fixed number of characters | Sentence endings (regex) | Headers, paragraphs, sections | Shifts in meaning between sentences |
| Overlap | Yes (course default 20 characters on 150) | Yes (course default 1 sentence on 5) | No | Not discussed |
| Chunk quality | Can cut words, lose context, split header from body | Good for most text | Cleanest, one full section per chunk | Most relevant |
| Effort | Lowest | Low | Low, if the structure is reliable | High, computationally expensive |
| Works on | Anything, code included | Prose | Well-formatted Markdown, documents you control | Any text |
| Course code | `chunk_by_char` | `chunk_by_sentence` | `chunk_by_section` | None |

## Decision rule

- You control the format (internal reports in Markdown) -> structure-based.
- Ordinary prose -> sentence-based.
- Anything else, or mixed content and code -> size-based with overlap, the course's reliable fallback and common production choice.
- Semantic chunking only when chunk relevance justifies the extra compute and complexity.

## See also

[[rag-chunking-and-embeddings]], [[rag-basics]]

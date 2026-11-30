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
  - introducing-retrieval-augmented-generation
---

# Prompt stuffing vs RAG

Whole document in the prompt, or retrieve only the relevant chunks.

|  | Whole document in the prompt | RAG |
| --- | --- | --- |
| Setup | Extract the text and paste it with the question | Chunk, embed, index ahead of time, search per query |
| Size | Capped by the prompt length limit | Scales to very large and multiple documents |
| Answer quality | Claude gets less effective on very long prompts | Claude focuses on relevant chunks, but a chunk may miss context |
| Cost and speed | Larger prompts cost more and run slower | Smaller prompts, cheaper and faster |
| Complexity | Minimal | Many technical decisions (chunking, search) |

## Decision rule

- Document fits in the prompt and simplicity matters most -> put it in the prompt.
- Very large documents, many documents, or cost and latency matter -> RAG.
- RAG trades simplicity for scalability and efficiency, so check the benefit is worth it.

## See also

[[rag-basics]], [[semantic-vs-lexical-search]], [[prompt-caching]]

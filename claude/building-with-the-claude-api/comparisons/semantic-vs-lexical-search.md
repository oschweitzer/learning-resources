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
  - text-embeddings
  - bm25-lexical-search
  - a-multi-index-rag-pipeline
---

# Semantic vs lexical search

Embeddings or BM25 to find the right chunks, and why the course ends up using both.

|  | Semantic search (embeddings) | Lexical search (BM25) | Hybrid (multi-index) |
| --- | --- | --- | --- |
| Matches on | Meaning and context | Exact terms, rare terms weighted higher | Both |
| How | Embed chunks and query, rank by cosine distance | Tokenise, count term frequency, weight by rarity | Run both, merge with reciprocal rank fusion |
| Needs | An embedding model (VoyageAI in the course) and a vector store | A BM25 index, no model | Both indexes behind one `Retriever` |
| Good at | "bug" in software vs medical sense, paraphrased questions | IDs, technical terms, specific phrases | Queries that mix meaning and exact references |
| Weak at | Exact strings such as `INC-2023-Q4-011` | Synonyms and conceptual questions | More moving parts |
| Score | Cosine distance, lower is closer | Index-specific scale | RRF score, sum of 1 / (k + rank) |

## Decision rule

- Questions phrased in natural language about topics -> semantic search.
- Queries containing IDs, codes or exact names -> add BM25.
- Production RAG over mixed content -> hybrid, fused by rank, never by raw score.

## See also

[[rag-chunking-and-embeddings]], [[rag-bm25-hybrid-search]], [[rag-basics]]

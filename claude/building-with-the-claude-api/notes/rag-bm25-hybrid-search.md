---
tags:
  - claude
  - claude-api
  - rag
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - bm25-lexical-search
  - a-multi-index-rag-pipeline
---

# BM25 and hybrid search

## What it is for

Semantic search finds content that is about the same thing, but it can miss exact terms. Adding a lexical search (BM25) and merging both result lists gives a hybrid retriever that catches IDs, codes and specific phrases as well as meaning.

## Key concepts

- The course example is the incident ID `INC-2023-Q4-011`. Embedding search returned the cybersecurity section that contains it, but also a financial section that never mentions it, because semantic search looks at conceptual similarity, not exact terms.
- Hybrid search runs semantic and lexical searches in parallel and then merges the results.
- BM25 (Best Match 25) is a common lexical algorithm for RAG. It tokenises the query, counts how often each term appears across the documents, gives rare terms a high weight and common words a low one, then ranks documents by how many high-weight terms they contain.
- In the example query "a INC-2023-Q4-011", the word "a" gets almost no weight and the incident ID gets a lot.
- BM25 suits technical terms, IDs and specific phrases. Semantic search handles context and meaning. The course calls them complementary.
- A `Retriever` class wraps several indexes (`VectorIndex`, `BM25Index`) that share the same interface (`add_document()` and `search()`). It forwards each document and each query to every index.
- You cannot simply concatenate the result lists, because each index scores on its own scale. Reciprocal rank fusion (RRF) merges by rank instead of score.
- RRF score of a document is the sum over indexes of 1 / (k + rank). A document ranked well in several indexes rises to the top.
- Because every index follows the same protocol, new ones (keyword, graph, domain-specific) can be added without touching the retriever.

## Code (Python SDK)

```python
store = BM25Index()
for chunk in chunk_by_section(text):
    store.add_document({"content": chunk})

results = store.search("What happened with INC-2023-Q4-011?", 3)
```

```python
retriever = Retriever(VectorIndex(), BM25Index())
for chunk in chunks:
    retriever.add_document({"content": chunk})

results = retriever.search("what happened with INC-2023-Q4-011?", k=3)
# search(query_text, k: int = 1, k_rrf: int = 60) merges with RRF
```

## Numbers and limits

- The RRF constant k is often 60. The course uses k = 1 to make the worked example easier to read.
- Worked example with k = 1. Section 2 ranked 1st (vector) and 2nd (BM25) scores 1/2 + 1/3 = 0.833. Section 6 ranked 3rd and 1st scores 0.75. Section 7 ranked 2nd and 3rd scores 0.583.
- The hybrid result for the incident query is Cybersecurity (section 10), then Software Engineering (section 2), then Legal (section 5).

## Pitfalls

- Concatenating raw scores from different indexes. Their scales do not match, so fuse ranks.
- Relying on embeddings alone for IDs, error codes or product references.
- The course `search()` skeleton is incomplete, so you have to write the RRF loop yourself.
- The course shows the gain on one query only. Evaluate on your own questions.

## See also

[[rag-basics]], [[rag-chunking-and-embeddings]], [[semantic-vs-lexical-search]]

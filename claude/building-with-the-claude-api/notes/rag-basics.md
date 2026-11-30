---
tags:
  - claude
  - claude-api
  - rag
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - introducing-retrieval-augmented-generation
  - the-full-rag-flow
  - implementing-the-rag-flow
---

# RAG basics

## What it is for

Retrieval augmented generation (RAG) lets Claude answer questions about documents that are too large, or too numerous, to paste into one prompt. Instead of sending the whole text, you split it into chunks ahead of time and, for each question, send only the chunks most relevant to it.

The course example is an 800-page financial report and the question "What risk factors does this company have?". Claude cannot see a private document unless its text is in the prompt.

## Key concepts

- The naive option puts the whole document in the prompt with the question. The course calls it possibly not the best solution, because prompts have a hard length limit, Claude gets less effective with very long prompts, and bigger prompts cost more and take longer.
- RAG adds a preprocessing step that splits the document into chunks. At query time a search step picks the relevant chunks (the Risk Factors section for a question about risks) and only those go into the prompt.
- Benefits listed by the course are focus on relevant content, scaling to very large documents and to multiple documents, and smaller prompts that are cheaper and faster.
- Costs listed by the course are the extra preprocessing step, the need for a search mechanism, chunks that may miss context Claude needs, and many possible ways to chunk.
- RAG trades simplicity for scalability and efficiency. Use it for very large or multiple documents, or when cost and speed matter. Otherwise prompt stuffing is simpler.
- The full flow has six steps. Steps 1 to 3 run ahead of time (chunk the text, embed each chunk, store the embeddings in a vector database). Steps 4 to 6 run per query (embed the question with the same model, find the closest embeddings, build the final prompt with the question and the retrieved chunks).
- A vector database is a store built for saving and searching long lists of numbers.
- Store the original chunk text (or a reference to it) next to each embedding, otherwise a search returns numbers nobody can read.
- The course sums RAG up as turning text into numbers, storing them efficiently and using mathematical similarity to find relevant content.
- The final prompt wraps the question and the retrieved chunk in XML tags such as `<user_question>` and `<report>`.

## Code (Python SDK)

The implementation lesson chains the helpers from earlier lessons (`chunk_by_section`, `generate_embedding`, `VectorIndex`).

```python
with open("./report.md", "r") as f:
    text = f.read()

chunks = chunk_by_section(text)                 # 1. chunk
embeddings = generate_embedding(chunks)          # 2. embed (accepts a list)

store = VectorIndex()                            # 3. store vector + text
for embedding, chunk in zip(embeddings, chunks):
    store.add_vector(embedding, {"content": chunk})

user_embedding = generate_embedding(
    "What did the software engineering dept do last year?"
)                                                # 4. embed the query
results = store.search(user_embedding, 2)        # 5. top 2 matches

for doc, distance in results:
    print(distance, doc["content"][:200])
```

## Numbers and limits

- Example document in the introduction: 800 pages.
- In the implementation demo the software engineering section came first with a cosine distance of 0.71 and the methodology section second with 0.72. Lower distance means more similar.

## Pitfalls

- Embed the question with the same model as the chunks, or the vectors are not comparable.
- Search returns cosine distance, so the best match has the smallest value, not the largest.
- Very close scores (0.71 against 0.72 in the demo) mean the ranking is weak evidence of relevance.
- The course says this plain semantic flow works for basic cases but misses some. Exact terms such as incident IDs need lexical search, see [[rag-bm25-hybrid-search]].
- Do not add RAG when the document fits comfortably in the prompt. It brings many technical decisions.

## See also

[[rag-chunking-and-embeddings]], [[rag-bm25-hybrid-search]], [[prompt-stuffing-vs-rag]], [[semantic-vs-lexical-search]], [[citations]]

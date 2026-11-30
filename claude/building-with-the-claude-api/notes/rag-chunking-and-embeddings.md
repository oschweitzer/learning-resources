---
tags:
  - claude
  - claude-api
  - rag
status: to-review
source: claude-academy
course: building-with-the-claude-api
lessons:
  - text-chunking-strategies
  - text-embeddings
  - the-full-rag-flow
---

# RAG chunking and embeddings

## What it is for

Chunking decides what pieces of a document can be retrieved. Embeddings turn each piece, and the user's question, into numbers so that the closest pieces can be found by meaning (semantic search).

## Key concepts

- Bad chunking puts irrelevant text in the prompt. The course example is a question about engineers fixing bugs that pulls in a medical passage, because that passage calls a pathogen a "bug".
- Size-based chunking cuts the text into equal-length strings. It is easy and works on any content, but it can cut words, lose context and separate a header from its section. Overlap (each chunk repeats a few characters of its neighbour) softens this.
- Structure-based chunking splits on headers, paragraphs or sections. It gives the cleanest chunks (one full section each) but only works when the structure is reliable. Plain text and many PDFs have no clear markers.
- Semantic-based chunking splits into sentences, measures how related consecutive sentences are with NLP, and groups related ones. It gives the most relevant chunks but is expensive and complex. The course shows no code for it.
- Sentence-based chunking splits on sentence endings with a regex and groups a few sentences with overlap. The course calls it a practical middle ground.
- The course recommendations are structure-based when you control the format (internal reports), sentence-based for most text, and size-based with overlap as the fallback for anything, code included. It also says size-based with overlap is often the production default. There is no single best strategy.
- An embedding is a list of numbers representing the meaning of a text. Each number scores some feature of the text, but nobody knows exactly which feature. The model learns that during training.
- Anthropic does not provide an embedding model, so the course uses VoyageAI (separate account and API key, `VOYAGE_API_KEY` in `.env`).
- Embedding APIs usually normalise vectors to a magnitude of 1.0, automatically.
- Cosine similarity is the cosine of the angle between two vectors. It goes from -1 (opposite) through 0 (unrelated, perpendicular) to 1 (very similar).
- Cosine distance is 1 minus cosine similarity, so values near 0 mean very similar. Vector databases often report this one.

## Code (Python SDK)

```python
def chunk_by_char(text, chunk_size=150, chunk_overlap=20):
    chunks, start = [], 0
    while start < len(text):
        end = min(start + chunk_size, len(text))
        chunks.append(text[start:end])
        start = end - chunk_overlap if end < len(text) else len(text)
    return chunks

def chunk_by_section(document_text):
    return re.split(r"\n## ", document_text)
```

```python
import voyageai
client = voyageai.Client()   # reads VOYAGE_API_KEY

def generate_embedding(text, model="voyage-3-large", input_type="query"):
    result = client.embed([text], model=model, input_type=input_type)
    return result.embeddings[0]
```

## Numbers and limits

- Course defaults are 150 characters with 20 of overlap for size-based chunks, and 5 sentences with 1 of overlap for sentence-based chunks.
- The course says each embedding value lies between -1 and +1.
- Normalised vectors have a magnitude of 1.0.
- In the toy two-dimension example the query scores 0.983 against the software chunk and 0.398 against the medical chunk.

## Pitfalls

- Mixing up similarity and distance. High similarity means low distance.
- Structure-based splitting on `\n## ` drops the marker from each chunk, so headers may need adding back (my observation, not stated in the course).
- In `chunk_by_char`, an overlap equal to or bigger than the chunk size never moves forward (my observation, not stated in the course).
- Reading meaning into individual embedding dimensions. Examples like "how formal" are only illustrations.
- Committing the Voyage API key. Keep it in `.env`.

## See also

[[rag-basics]], [[rag-bm25-hybrid-search]], [[size-vs-structure-vs-semantic-chunking]], [[semantic-vs-lexical-search]]

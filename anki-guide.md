# Anki guide

Every subject with flashcards keeps its deck in its own `anki/` folder, as a TSV file Anki can import directly:

| Subject | Deck file | Anki deck |
| --- | --- | --- |
| AWS Solutions Architect Associate | [`aws/saa-c03/anki/aws-saa-c03.tsv`](aws/saa-c03/anki/aws-saa-c03.tsv) | `AWS::SAA-C03` |
| Azure Administrator (AZ-104) | [`azure/az-104/anki/azure-az-104.tsv`](azure/az-104/anki/azure-az-104.tsv) | `Azure::AZ-104` |
| Azure Fundamentals (AZ-900) | [`azure/az-900/anki/azure-az-900.tsv`](azure/az-900/anki/azure-az-900.tsv) | `Azure::AZ-900` |
| Claude API (Anthropic Academy) | [`claude/building-with-the-claude-api/anki/claude-api.tsv`](claude/building-with-the-claude-api/anki/claude-api.tsv) | `Claude::API` |
| Java (JDK 25 and Spring Boot 4) | [`java/anki/java.tsv`](java/anki/java.tsv) | `Java::Core` |

All decks share the same format, so the setup below is done once.

## File format

- GUIDs are stable (first 16 hex characters of the SHA-1 of the front). Re-importing a file updates existing cards instead of creating duplicates.
- One piece of information per card, preferably decision cards, figures and limits.

| Note type | Fields | TSV columns |
| --- | --- | --- |
| `Basic (with Why)` | Front, Back, Why | 4, 5, 7 |
| `Cloze` | Text, Back Extra | 4, 5 |

Columns: 1 GUID, 2 note type, 3 deck, 4 front / text, 5 back / extra, 6 tags, 7 why.

## One-time setup

The `Basic (with Why)` note type does not exist by default:

1. Anki: *Tools > Manage Note Types > Add > Add: Basic*, name it `Basic (with Why)`.
2. *Fields*: add a third field `Why` (the first two are `Front` and `Back`).
3. *Cards > Back Template*: append `{{#Why}}<hr>{{Why}}{{/Why}}` at the end.

`Cloze` is the built-in cloze note type.

## Import

1. *File > Import*, choose the deck's `.tsv` file.
2. The `#separator`, `#html`, `#guid column`, `#notetype column`, `#deck column`, `#tags column` headers are read automatically.
3. Check that the fields are mapped as in the table above, then *Import*.
4. For later imports, choose "Update existing notes".

Alternative without a custom note type: import as `Basic` and ignore the `Why` column.

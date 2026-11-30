# Anki cards: AZ-104

File: [`azure-az-104.tsv`](azure-az-104.tsv) (354 cards: 319 `Basic (with Why)`, 35 `Cloze`). Written from the AZ-104 study guide, skills measured as of 17 April 2026, the matching Microsoft Learn modules and the Azure documentation. One piece of information per card, with scenario cards ("which tool", "what's missing") where the exam tests troubleshooting.

## Contents

- Deck: `Azure::AZ-104`.
- Every card carries `azure` and `az-104`.
- Domain tags: `d1-identity-governance`, `d2-storage`, `d3-compute`, `d4-networking`, `d5-monitor-backup`, plus `prerequisites` for the tooling cards.
- Section tags, matching the sessions of the [study plan](../study-plan.md):

| Section tag | Cards | Session | Section tag | Cards | Session |
| --- | --- | --- | --- | --- | --- |
| `tooling` | 6 | 1 | `containers` | 16 | 16 |
| `entra-users-groups` | 20 | 2 | `vnet` | 12 | 17 |
| `rbac` | 16 | 3 | `peering-routing` | 12 | 18 |
| `governance` | 21 | 4, 5 | `nsg-bastion` | 14 | 19 |
| `cost` | 7 | 5 | `endpoints` | 10 | 20 |
| `storage-accounts` | 13 | 6 | `dns` | 9 | 20 |
| `storage-access` | 15 | 7 | `load-balancing` | 16 | 21 |
| `blob` | 13 | 8 | `network-watcher` | 10 | 22 |
| `files` | 14 | 9 | `monitor` | 15 | 23 |
| `arm-bicep` | 16 | 11 | `alerts` | 10 | 24 |
| `vm` | 17 | 12, 14 | `backup` | 17 | 25 |
| `vm-availability` | 11 | 13 | `site-recovery` | 9 | 26 |
| `app-service` | 21 | 15 | `aws-bridge` | 14 | any time |

The 14 `aws-bridge` cards map AWS services and concepts to their Azure equivalent. They are not exam objectives, so suspend them if you only want exam content.

To study one section after its session, create a filtered deck with the search `deck:Azure::AZ-104 tag:storage-access is:new` (replace the tag).

Note types, one-time setup and import steps are shared by every deck: see the [Anki guide](../../../anki-guide.md).

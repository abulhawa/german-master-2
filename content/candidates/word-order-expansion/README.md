# B1/B2 word-order expansion

The [family map](../word-order-pilot/README.md) targets 25 items in each of
12 B1 and 12 B2 families. The 60 authored pilot items and these 540
template-generated items fill that target. The six packs are candidate
assets for the Android preview.

Each family has two curated sentence patterns with compatible vocabulary
banks. A question holds a stable exercise ID and revision. Punctuation stays
with its intended chip. The author-supplied alternate permutations are
explicit. The generator rejects duplicate canonical sentences, duplicate
chip labels, invalid permutations and answers that lose final punctuation.
The Android grading test checks all 600 questions, their accepted orders,
an order that violates the required opening and a missing-chip submission.

Regenerate with `node content/candidates/word-order-expansion/generate.mjs`
and verify the checked-in assets with the same command plus `--check`.
Keep generated candidate IDs pinned once they are ready for release. Apply
grading corrections in a new revision.

The German review checked the sentence patterns, phrase substitutions and
accepted orders across all 24 families. Revision 2 fixes wording in B1
questions and accepts additional natural orders in the B2 infinitive,
indirect-question and temporal-clause families. The history asset supplies
the original rubrics for saved revision 1 questions.

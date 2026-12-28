# Domain Docs

How the engineering skills should use this repo's domain documentation.

## Before exploring, read these

- **`GLOSSARY.md`** at the repo root, and the ADRs in **`docs/adr/`** that touch the area you're about to work in. Neither exists yet; `/domain-modeling` creates them when there is something to record.
- **`docs/calendars/<CODE>.md`** for the calendar you're working on.
- **`docs/OBSERVANCE_PATTERNS.md`** before adding or changing an observance.

## Using domain terms

When your output names a domain concept, such as in an issue title, use the term as the glossary defines it. If the concept isn't there, either the project doesn't use that word or the glossary has a gap to fill with `/domain-modeling`.

## Flag ADR conflicts

If your output contradicts an existing ADR, say so instead of silently overriding it.

---
name: legend-pure-guide
description: Use when authoring, repairing, or reviewing FINOS Legend and Pure code, especially for classes, derived properties, collection pipelines, graphFetch/serialize, TDS projection, mappings, runtimes, services, service stores, and service-store-backed flows. Helps enforce canonical section shapes, multiplicity safety, service-store connection forms, and common repair patterns.
---

# Legend Pure Guide

Use this skill when the task is to write, repair, or review FINOS Legend / Pure code and the model
needs portable domain guidance rather than repo-specific implementation details.

Primary payload:
- [references/payload-v1.md](references/payload-v1.md)

Use the payload by default for:
- multi-section Legend authoring
- mappings, runtimes, services, and service stores
- repair tasks
- tasks where exact canonical shapes matter

Optional background references:
- [references/optional-llmtxt/modeling-approach.llm.txt](references/optional-llmtxt/modeling-approach.llm.txt)
- [references/optional-llmtxt/pure.llm.txt](references/optional-llmtxt/pure.llm.txt)
- [references/optional-llmtxt/query-writing.llm.txt](references/optional-llmtxt/query-writing.llm.txt)
- [references/optional-llmtxt/stdlib.llm.txt](references/optional-llmtxt/stdlib.llm.txt)
- [references/optional-llmtxt/stdlib-reference.llm.txt](references/optional-llmtxt/stdlib-reference.llm.txt)
- [references/optional-llmtxt/dataspace.llm.txt](references/optional-llmtxt/dataspace.llm.txt)

Use these only as secondary background when:
- the harness explicitly wants broader modeling intuition
- the task is exploratory and not heavily exact-shape-sensitive
- you want extra reference material beyond the calibrated payload

## Minimal Operating Rules

- Return Pure or Legend code only unless the task explicitly asks for prose.
- Make multiplicity explicit.
- Prefer canonical Legend section shapes over plausible variants.
- Use `ServiceStoreConnection` for service-store-backed flows when a connection section is needed.
- For optional scalars, use `->toOne()` before scalar methods.
- For computed fields using `$this`, repair to a derived property rather than keeping a stored field declaration.

## Use It For

- `###Pure` modeling
- derived properties vs stored/defaulted fields
- optional-safe scalar handling
- collection pipelines
- `graphFetch` and `serialize`
- TDS `project([...], [...])`
- `###Mapping`, `###Relational`, `###Runtime`, `###Service`
- service-store-backed flows
- repairing invalid Pure while preserving intent

## Frequent Traps

- do not write `fullName: String[1] = ...` when you mean a derived property
- do not convert a real defaulted field into a derived property
- do not write `if(cond, a, b)`; use lambda branches
- do not call scalar methods directly on optional scalars
- do not use plain `Connection` for service-store-backed flows when `ServiceStoreConnection` is required
- do not switch to relation-style `project(~[...])` when the task wants the older `project([...], [...])` form

## Workflow

1. Read [references/payload-v1.md](references/payload-v1.md) before doing any fragile or multi-section task.
2. Treat the payload as the source of truth for canonical shapes.
3. Load the optional `.llm.txt` references only when broader background is useful and exact-shape steering is less critical.
4. Prefer the smallest section set that satisfies the task.
5. If a task asks for a known Legend section shape, prefer the canonical form over a clever variant.

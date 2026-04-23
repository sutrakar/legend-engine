# Data Modelling In Pure

This folder is a handbook for experienced data modelers who are new to Pure.

It explains Pure primarily as a modeling language, not as a tour of the whole Legend
platform. The goal is to make the core mental model clear:

- what Pure is for
- why it looks the way it does
- how a Pure model is structured
- how executable logic belongs inside a model
- where core modeling stops and adjacent Legend concerns begin

## Who This Is For

This handbook assumes you already know data modeling.

It does not try to teach:

- basic class modeling
- cardinality as a concept
- why metadata matters
- why constraints exist

It does explain what is distinctive about Pure:

- types and multiplicities are part of normal authoring
- absence is modeled through multiplicity, not `null`
- derivations and constraints live inside the model
- functions and lambdas are normal modeling tools
- Pure is expression-oriented and immutable by default

## Reading Order

Read the chapters in order on the first pass:

1. [01-why-pure-for-modelers.md](01-why-pure-for-modelers.md)
2. [02-the-shape-of-a-pure-model.md](02-the-shape-of-a-pure-model.md)
3. [03-types-multiplicity-and-values.md](03-types-multiplicity-and-values.md)
4. [04-core-modeling-constructs.md](04-core-modeling-constructs.md)
5. [05-executable-modeling.md](05-executable-modeling.md)
6. [06-model-metadata-and-semantics.md](06-model-metadata-and-semantics.md)
7. [07-patterns-and-common-mistakes.md](07-patterns-and-common-mistakes.md)

Use [REPO_LINKAGES.md](REPO_LINKAGES.md) only when you want source authority, adjacent-topic
links, or a map back to `pure-language-v3/`.

## What This Handbook Covers

The main narrative stays inside the core `###Pure` modeling surface:

- classes, enums, associations, inheritance, and profiles
- multiplicity, optionality, collections, and values
- derived properties, constraints, and defaults
- functions, lambdas, `let`, `if`, and pipelines
- modeling patterns that hold up in real projects

## What This Handbook Does Not Try To Teach

These topics matter in Legend, but they are outside the main narrative here:

- mappings
- relational modeling
- runtimes and connections
- services and service stores
- graph fetch and serialized delivery shapes beyond short boundary notes
- platform tooling internals

Those topics are linked from [REPO_LINKAGES.md](REPO_LINKAGES.md) so the main handbook can
stay modeling-first.

## Core Mental Model In One Page

Pure is not just a place to declare classes. It is a typed, executable modeling language.

That means:

- the model does not stop at structure
- business meaning can live in derived properties, helper functions, and constraints
- multiplicity is part of the type story and therefore part of the meaning
- most logic is written as expressions over values and collections
- the same language can later participate in mappings, runtimes, and services without forcing
  those concerns into the core model

If you keep one idea in mind while reading, keep this one:

Pure wants the model to be explicit enough that logic can stay close to meaning without turning
the model into mutable application code.

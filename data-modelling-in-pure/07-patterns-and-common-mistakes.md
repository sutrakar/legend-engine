# Patterns And Common Mistakes

Once the syntax is familiar, the main question becomes: what does good Pure modeling look like
in practice?

This chapter answers that question by focusing on durable habits and common failure modes.

## Pattern: Model First, Then Compute

Start with explicit domain types before writing large amounts of logic.

Good sequence:

1. model the core entities
2. decide multiplicities
3. add derived properties and constraints
4. add small reusable helper functions

This produces models that stay readable when the surrounding platform gets larger.

Bad sequence:

1. start writing query logic
2. discover the domain shape implicitly
3. patch missing semantics later with casts and `toOne()`

That almost always leads to brittle code.

## Pattern: Decide Multiplicity Early

Multiplicity mistakes are among the most common Pure mistakes.

Make the decision early:

- mandatory
- optional
- collection

Then write logic that matches that decision.

Good:

```pure
if($c.email->isEmpty(), |'no email', |$c.email->toOne())
```

Bad:

```pure
$c.email->toOne()
```

The bad version may compile in some contexts, but it hides uncertainty instead of modeling it.

## Pattern: Keep Reusable Logic Small

Small helper functions improve the model more than giant all-purpose expressions.

Good:

```pure
function retail::rules::isActive(c: retail::domain::Customer[1]): Boolean[1]
{
  $c.status == retail::reference::CustomerStatus.ACTIVE
}
```

Then compose helpers in larger logic.

Benefits:

- clearer intent
- easier testing and reading
- less duplication

## Pattern: Use Pipelines For Collection Work

Pipelines are the normal Pure style for collection processing.

Good:

```pure
$customers
  ->filter(c|retail::rules::isActive($c))
  ->map(c|$c.fullName())
  ->sortBy(x|$x)
```

Avoid replacing a clear pipeline with awkward positional or ad hoc work when the logic is
inherently collection-based.

## Pattern: Keep Imports Local And Explicit

Imports are section-local. Treat them that way.

Good:

```pure
###Pure
import retail::domain::*;

###Mapping
import retail::domain::*;
```

Bad assumption:

- "the file already imported that type above"

That assumption breaks quickly in multi-section files.

## Pattern: Use Profiles For Structured Metadata

If metadata has repeatable meaning, model it with profiles.

Good:

- ownership
- business classification
- structured documentation tags
- governed statuses

Bad:

- inventing many one-off tags with no shared meaning
- using comments when the metadata must be machine-readable

## Pattern: Keep Core Model And Delivery Boundaries Separate

Core modeling is not the place to explain every runtime, service, or mapping detail.

Good separation:

- domain and rules in `###Pure`
- realization in mapping and runtime sections
- service contract in service sections

This separation protects the model from delivery churn.

## Mistake: Writing Pure As Mutable OO Code

Pure is not at its best when written as if every problem were imperative state manipulation.

Symptoms:

- overuse of stepwise local bindings to imitate mutation
- awkward control-flow shape
- resistance to collection pipelines

Corrective move:

- think in values, shapes, and transformations

## Mistake: Abusing `toOne()`

`toOne()` is useful, but it is also a common escape hatch for weak modeling.

Use it only when the logic truly expects one value.

Warning signs:

- repeated `toOne()` calls on values modeled as optional
- `toOne()` used because multiplicity was never thought through
- `toOne()` scattered through business logic without prior emptiness checks

The fix is usually not "use `toOne()` more carefully". The fix is "improve the model shape".

## Mistake: Mixing Object And Tabular Thinking

Keep object-shaped logic and tabular logic conceptually separate.

Object-shaped logic is about domain navigation and derived meaning.

Tabular logic is about rows, columns, grouping, and projection.

Both matter in Legend, but they are different mental models.

## Mistake: Letting Platform Concerns Colonize The Model

It is easy to let service, runtime, or store concerns dominate the way the model is explained.

That makes the core model harder to reuse and harder to teach.

The core handbook should stay centered on:

- domain structure
- multiplicity
- derivation
- constraints
- reusable model logic

Everything else should appear as a boundary note or an adjacent topic.

## A Production-Shaped Habit Set

Good Pure modelers tend to:

- make multiplicity decisions early
- keep core types explicit
- place derivations close to meaning
- factor reusable logic into small helpers
- use profiles for structured metadata
- keep imports and section boundaries explicit
- delay wider platform concerns until the core model is solid

## Final Checklist

When reviewing a Pure model, ask:

1. Are the domain types clear?
2. Are multiplicities doing real semantic work?
3. Do derivations and constraints express domain truth?
4. Is reusable logic small and readable?
5. Are imports and section boundaries explicit?
6. Are platform concerns kept out of the core narrative where possible?

## What To Internalize

- Good Pure modeling is explicit, small, and semantically honest.
- Most bad Pure is really one of three things: weak multiplicity thinking, imperative habits, or
  blurred boundaries.
- A clean core model makes the wider Legend stack easier to use later.

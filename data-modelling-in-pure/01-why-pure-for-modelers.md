# Why Pure For Modelers

Pure is best understood as executable modeling.

A Pure model does not only declare entity shapes. It also carries the logic that gives those
shapes operational meaning: derivations, constraints, helper functions, and collection-based
transformations. That design choice is the reason Pure feels different from schema-only systems
and from conventional object-oriented code.

## What Problem Pure Solves

Many modeling stacks split the work across several layers:

- one language for structure
- one language for validation
- one language for query or transformation
- one host language for orchestration

Pure collapses much of that split. The same core language can express:

- domain types
- cardinality
- derived business values
- invariants
- reusable logic over model instances

This matters because the model stays closer to intent. A reader does not have to jump between
unrelated notations to answer basic questions such as:

- is this value optional or mandatory
- what makes an object valid
- how is this display label derived
- what is the reusable business rule behind this filter

## What Makes Pure Unusual

Four choices shape almost everything else in the language.

### 1. The Model Is Executable

Pure assumes the model should do more than declare fields.

You can define derived properties and functions directly against the domain model:

```pure
Class model::Customer
{
  firstName: String[1];
  lastName: String[1];

  fullName()
  {
    $this.firstName + ' ' + $this.lastName
  }: String[1];
}
```

The important point is not the syntax. It is the boundary decision:

- derived meaning belongs in the model
- model logic is a first-class artifact

### 2. Multiplicity Is Central

Pure treats cardinality as part of the type story, not as an afterthought.

These are different and meaningful contracts:

- `String[1]`
- `String[0..1]`
- `String[*]`

That means optionality and plurality are visible at declaration time and at use sites.
Modeling mistakes around absence and collections become much harder to hide.

### 3. Absence Is Usually A Collection Shape, Not `null`

In Pure, optional values are typically modeled as `[0..1]`, and no-value is often expressed as
the empty collection `[]`.

That forces the reader to confront shape:

- exactly one
- maybe one
- many

This is one of the main reasons Pure code often looks more deliberate than ad hoc OO code.

### 4. Logic Is Expression-Oriented

Pure is functional and immutable in style. Logic is written as expressions that produce values,
not as stepwise mutation of state.

That leads to idioms like:

```pure
$customers
  ->filter(c|$c.status == model::CustomerStatus.ACTIVE)
  ->map(c|$c.fullName())
  ->sortBy(name|$name)
```

For modelers, this is a good fit. Most business rules are transformations, selections, and
checks over already-defined domain values.

## Why This Design Is Useful For Domain Modeling

Pure encourages a specific discipline:

- declare the domain clearly
- decide multiplicity early
- put derived meaning close to the model
- keep reusable rules small and explicit
- separate core model logic from delivery or runtime concerns

That discipline improves three things.

### Clarity

The model becomes a place where structural and behavioral meaning can be read together.

### Reuse

The same derived concepts and helper functions can support constraints, projections, services,
and downstream queries without re-inventing the rule in another layer.

### Platform Neutrality

The model can express intent without committing too early to a database, an API shape, or a
service boundary.

## What Pure Is Not

Pure is not best approached as:

- Java with unusual punctuation
- a JSON schema replacement
- a relational DSL with classes attached
- a mutable application programming language

It is closer to a typed semantic model with executable semantics.

That is why Pure code often reads cleanly when it is authored well, and awkwardly when someone
tries to force imperative habits into it.

## A Minimal Example

This small model shows the core idea:

```pure
Enum model::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}

Class model::Customer
[
  activeCustomersNeedEmail:
    $this.status != model::CustomerStatus.ACTIVE || !$this.email->isEmpty()
]
{
  customerId: String[1];
  firstName: String[1];
  lastName: String[1];
  email: String[0..1];
  status: model::CustomerStatus[1] = model::CustomerStatus.PROSPECT;

  fullName()
  {
    $this.firstName + ' ' + $this.lastName
  }: String[1];
}
```

Even in this small slice, the model already expresses:

- structural shape
- optionality
- a default
- a derived value
- a business constraint

That is the language working as intended.

## Where The Core Model Stops

Pure can participate in a much wider stack, but this handbook deliberately stops before those
delivery surfaces become the main story.

The core model answers:

- what the domain is
- what values are allowed
- how important business values are derived
- what reusable logic belongs close to the model

Other Legend sections answer different questions:

- how the model maps to stores
- how data is realized and executed
- how services are exposed

Those boundaries matter. If you collapse them too early, the model becomes harder to read and
harder to reuse.

## What To Internalize Before Moving On

- Pure is a modeling language with executable semantics.
- Multiplicity is not a detail; it is part of meaning.
- Derived properties and constraints belong inside the model when they express domain truth.
- The language is expression-oriented, immutable, and collection-friendly.
- The model should stay conceptually clean even though the wider Legend stack can do much more.

# Model Metadata And Semantics

Once the structural and executable core is clear, the next step is understanding the semantic
features that change what a model means without changing its visible shape very much.

For most modelers, the important topics are:

- profiles
- tagged values and stereotypes
- defaults
- equality
- a small set of semantic rules that explain surprising behavior

This chapter keeps the focus on what affects modeling meaning directly.

## Profiles Provide Structured Metadata

Profiles define namespaces for metadata.

```pure
Profile retail::meta::documentation
{
  stereotypes: [master, derived];
  tags: [definition, owner];
}
```

You can then apply that metadata to model elements:

```pure
Class <<retail::meta::documentation.master>>
      {retail::meta::documentation.definition = 'Primary customer record',
       retail::meta::documentation.owner = 'Customer Domain'}
    retail::domain::Customer
{
  customerId: String[1];
}
```

This is better than relying on comments alone when the metadata should be machine-readable and
systematic.

## Stereotypes Versus Tags

The distinction is simple and useful.

- stereotypes classify something
- tags attach named values to something

Typical uses:

- stereotype: `master`, `deprecated`, `regulated`
- tag: definition text, ownership, external code, governance notes

Use profiles when metadata has structure and repeatable meaning. Do not create a profile just to
store arbitrary prose that no one will interpret consistently.

## Defaults Clarify Baseline Meaning

Defaults belong on simple properties:

```pure
Enum retail::reference::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}

Class retail::domain::Customer
{
  status: retail::reference::CustomerStatus[1] = retail::reference::CustomerStatus.PROSPECT;
}
```

This expresses a semantic baseline:

- a customer starts as `PROSPECT` unless stated otherwise

That is a modeling statement, not just a programming convenience.

## Equality Matters When Identity Matters

Pure supports model-defined equality using the built-in equality profile.

```pure
###Pure
import meta::pure::profiles::*;

Class retail::domain::Product
{
  <<equality.Key>> sku: String[1];
  <<equality.Key>> market: String[1];
  displayName: String[1];
}
```

This matters when business identity is not the same as object instance identity. It is
especially relevant for:

- master data
- reference entities
- natural keys
- deduplication-sensitive logic

If equality semantics matter to the domain, make them explicit.

## Constraints, Defaults, And Metadata Work Together

These features often reinforce each other:

- profile metadata says what kind of thing this is
- defaults express baseline state
- constraints express validity rules

Example:

```pure
Profile retail::meta::documentation
{
  stereotypes: [master];
  tags: [definition, owner];
}

Enum retail::reference::AccountStatus
{
  OPEN,
  CLOSED
}

Class <<retail::meta::documentation.master>>
    retail::domain::Account
[
  closedAccountsNeedDate:
    $this.status != retail::reference::AccountStatus.CLOSED || !$this.closedOn->isEmpty()
]
{
  accountId: String[1];
  status: retail::reference::AccountStatus[1] = retail::reference::AccountStatus.OPEN;
  closedOn: Date[0..1];
}
```

This is compact but semantically rich:

- metadata classifies the model element
- default sets the baseline lifecycle state
- constraint protects the business rule

## Semantic Rules That Matter In Practice

You do not need every compiler detail. You do need a few rules that explain how Pure behaves.

### Expressions Are Primary

Function bodies and derived property bodies evaluate to the value of the final expression.

This is why `let`, `if`, and pipelines feel natural in the language. Logic is value-oriented.

### `let` Is Block-Scoped

A `let` binding exists only in the body where it is declared. It is a local name, not a mutable
slot.

### `if` Chooses Between Value-Producing Branches

The branch arguments are lambdas because Pure is selecting which expression to evaluate.

### Shape Errors Are Often Semantic Errors

Many modeling bugs in Pure are really multiplicity mistakes:

- treating `[0..1]` as `[1]`
- forcing a collection to one value without justification
- forgetting that an aggregation may return optional output

### Type Narrowing Should Be Deliberate

When inheritance or heterogeneous values are involved:

- `instanceOf` tests type membership
- `subType(@Type)` narrows through subtype reasoning
- `cast(@Type)` asserts a type

Modelers do not need to overuse these, but they should understand what they mean.

## What Modelers Usually Overlook

Three things regularly cause confusion.

### Metadata Is Not Decoration

When profiles are used well, they capture structured semantics that comments cannot.

### Defaults Are Part Of Meaning

Defaults are easy to dismiss as implementation detail, but they often encode a real business
starting point.

### Equality Needs Intent

If identity matters and is left implicit, downstream behavior can become inconsistent.

## What To Internalize Before Moving On

- Profiles provide structured metadata.
- Stereotypes classify; tags attach named values.
- Defaults and equality rules affect model meaning, not just implementation mechanics.
- The most common surprises in Pure come from expression semantics and multiplicity semantics.

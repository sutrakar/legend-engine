# The Shape Of A Pure Model

The main modeling surface in Pure is the `###Pure` section.

That statement is more important than it first appears. Pure files can contain many section
families, but most domain modeling belongs in `###Pure`. The rest of the platform adds adjacent
surfaces for mapping, runtime, service, and delivery concerns.

## Start With `###Pure`

A file can contain one or more `###...` sections. For core domain authoring, the normal place to
work is:

```pure
###Pure
Class model::Customer
{
  customerId: String[1];
}
```

This is the section where you define:

- classes
- enums
- associations
- profiles
- functions
- measures and primitive extensions when needed

For a modeler, that is the center of gravity.

## Packages Are The Namespace Structure

Pure uses package paths in declaration names:

```pure
Class retail::domain::Customer
{
  customerId: String[1];
}
```

Treat package naming as part of the model design. Good package structure does at least three
things:

- groups domain concepts coherently
- separates domains from technical support code
- makes imports predictable

Reasonable modeling-oriented conventions include:

- `retail::domain::*` for the core business model
- `retail::reference::*` for controlled vocabularies and supporting lookup types
- `retail::rules::*` for top-level helper functions that do not belong as derived properties

## Imports Are Local To A Section

Imports are not file-global. They apply to the current section only.

```pure
###Pure
import retail::domain::*;

Class retail::rules::CustomerSummary
{
  customer: Customer[1];
}
```

If the same file also has a `###Mapping` section, that section must import what it needs for
itself. Do not assume one section inherits another section's imports.

Only wildcard imports are supported:

```pure
import retail::domain::*;
import retail::reference::*;
```

This encourages explicit package hygiene rather than highly selective import lists.

## The Smallest Useful Model

The smallest valid model is not necessarily the smallest useful one.

For learning purposes, a compact but honest first slice looks like this:

```pure
###Pure
Enum retail::domain::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}

Class retail::domain::Customer
{
  customerId: String[1];
  status: retail::domain::CustomerStatus[1];
}
```

This already shows two fundamental ideas:

- declarations are package-qualified
- types and multiplicities appear directly in properties

## The Main Declaration Shapes

Most modelers will spend their time with a small declaration set.

### Class

```pure
Class retail::domain::Customer
{
  customerId: String[1];
  firstName: String[1];
}
```

### Enum

```pure
Enum retail::domain::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}
```

### Association

```pure
Class retail::domain::Customer
{
  customerId: String[1];
}

Class retail::domain::Order
{
  orderId: String[1];
}

Association retail::domain::CustomerOrder
{
  customer: retail::domain::Customer[1];
  orders: retail::domain::Order[*];
}
```

### Profile

```pure
Profile retail::meta::documentation
{
  stereotypes: [master];
  tags: [definition, owner];
}
```

### Function

```pure
function retail::rules::customerLabel(c: retail::domain::Customer[1]): String[1]
{
  $c.customerId + ' - ' + $c.firstName
}
```

These forms are enough to model a surprising amount of real business meaning.

## File Anatomy

A practical Pure modeling file usually has this anatomy:

1. `###Pure`
2. imports for the section
3. related declarations grouped by domain concern

Example:

```pure
###Pure
import retail::domain::*;
import retail::reference::*;

Enum retail::reference::CountryCode
{
  GB,
  IN,
  US
}

Class retail::domain::Address
{
  line1: String[1];
  city: String[1];
  country: retail::reference::CountryCode[1];
}

Class retail::domain::Customer
{
  customerId: String[1];
  address: retail::domain::Address[0..1];
}
```

The file is not required to define only one element. Group related declarations when that helps
readability and local coherence.

## How To Think About Structure

Three structural rules are useful in practice.

### Keep Domain Declarations Close

If two classes are part of the same concept slice, keeping them nearby often makes the model
easier to read than scattering them too early.

### Keep Imports Explicit

Because imports are section-local, each section should state its dependencies clearly.

### Let Packages Carry Boundaries

Packages should tell the reader whether something is:

- domain structure
- reusable rule logic
- metadata
- reference vocabulary

That matters more than trying to make every file tiny.

## What Belongs Outside `###Pure`

This handbook keeps the core model in `###Pure` because that is where modeling meaning belongs.

Other sections exist for other jobs:

- `###Mapping` for how model elements are realized from a source
- `###Relational` for relational store assets
- `###Runtime` and `###Connection` for execution context
- `###Service` for exposed service contracts
- `###Data` for embedded data and fixtures

Those sections are important, but they are not the first thing a modeler should learn.

## A Business-Shaped Example

This is a small but realistic file layout:

```pure
###Pure
import retail::reference::*;

Enum retail::reference::OrderStatus
{
  DRAFT,
  PLACED,
  SHIPPED,
  CANCELLED
}

Class retail::domain::OrderLine
{
  sku: String[1];
  quantity: Integer[1];
  unitPrice: Decimal[1];
}

Class retail::domain::Order
{
  orderId: String[1];
  status: retail::reference::OrderStatus[1];
  lines: retail::domain::OrderLine[1..*];
}
```

This file shows the model shape Pure expects:

- section first
- package-qualified declarations
- explicit types
- explicit multiplicities

## What To Internalize Before Moving On

- `###Pure` is the main modeling surface.
- Package structure is part of model design.
- Imports are section-local and wildcard-based.
- The important declaration forms are class, enum, association, profile, and function.
- A Pure model should look organized by business meaning, not by platform mechanics.

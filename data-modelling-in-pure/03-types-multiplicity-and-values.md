# Types, Multiplicity, And Values

If you already know data modeling, the most important Pure adjustment is this:

types are never the whole story. Multiplicity is equally important.

In Pure, a property type without multiplicity is incomplete. `String[1]`, `String[0..1]`, and
`String[*]` are not cosmetic variants. They are different contracts, and downstream logic must
respect that difference.

## `Any` And `Nil`

Pure has both a top type and a bottom type, and a modeler should know what they mean in practice.

### `Any`

`Any` is the top type. Everything is a subtype of it.

This matters when a function truly needs to accept heterogeneous input, for example in generic
utilities or `match`-oriented logic:

```pure
function retail::rules::describeValue(value: Any[1]): String[1]
{
  $value->toString()
}
```

Use `Any` deliberately. It is useful, but it also pushes narrowing work onto the caller or the
downstream logic.

### `Nil`

`Nil` is the bottom type.

In ordinary authoring, the practical facts are:

- empty collection literals often start as `Nil[0]`
- context then widens them to the required type
- this is one reason `[]` can participate flexibly in optional-return logic

You rarely write `Nil` directly, but understanding it makes the empty-collection story much less
mysterious.

## Primitive Types You Will Actually Use

Pure has a broader type system, but ordinary domain models mostly use a small set of primitives:

- `String`
- `Boolean`
- `Integer`
- `Float`
- `Decimal`
- `Date`
- `DateTime`
- `StrictDate`
- `StrictTime`
- `LatestDate`

Examples:

```pure
customerId: String[1];
isPreferred: Boolean[1];
loyaltyPoints: Integer[1];
discountRate: Decimal[0..1];
registeredOn: StrictDate[1];
lastUpdatedAt: DateTime[0..1];
nextReviewTime: StrictTime[0..1];
```

The point is not to memorize every primitive. The point is to model business values explicitly
and keep their cardinality visible.

## Multiplicity Is Part Of Meaning

The standard multiplicity forms are:

- `[1]` exactly one
- `[0..1]` optional
- `[*]` zero or more
- `[1..*]` one or more
- `[n..m]` bounded range

Example:

```pure
Class retail::domain::Customer
{
  customerId: String[1];
  preferredName: String[0..1];
  alternateEmails: String[*];
  orders: retail::domain::Order[*];
}
```

A modeler should read this as business shape, not syntax trivia:

- a customer must have one `customerId`
- may have one preferred name
- may have many alternate emails
- may have many orders

## Optionality Without `null`

Pure usually models absence through multiplicity rather than a dedicated null value.

That means the optional case is generally `[0..1]`, and the no-value case is often represented
as the empty collection `[]`.

This is why optional-safe logic looks like this:

```pure
Class retail::domain::Customer
{
  customerId: String[1];
  firstName: String[1];
  preferredName: String[0..1];
}

function retail::rules::displayPreferredName(c: retail::domain::Customer[1]): String[1]
{
  if($c.preferredName->isEmpty(), |$c.firstName, |$c.preferredName->toOne())
}
```

The code is explicit about shape:

- test whether the optional value is empty
- only force one value when the logic genuinely expects one

## `Nil` And Empty Collections

You do not need a deep metamodel treatment of `Nil` to model effectively, but you do need the
practical rule: `[]` is the empty collection literal, and it often starts as `Nil[0]` until
context narrows it.

This matters most in optional-return logic:

```pure
Class retail::domain::Order
{
  orderId: String[1];
  placedAt: StrictDate[1];
}

function retail::rules::latestHighValueOrder
(
  orders: retail::domain::Order[*]
): retail::domain::Order[0..1]
{
  if(
    $orders->isEmpty(),
    |[],
    |$orders->sortBy(o|$o.placedAt)->last()
  )
}
```

The empty branch is not a special null token. It is the zero-value branch for an optional result.

## Collections Are Normal, Not Exceptional

Pure assumes many operations will naturally work over collections.

Collection literals:

```pure
[]
['A', 'B', 'C']
[
  ^retail::domain::OrderLine(sku='A-1', quantity=2, unitPrice=10.50d),
  ^retail::domain::OrderLine(sku='B-3', quantity=1, unitPrice=25.00d)
]
```

This matters because Pure encourages collection transforms as the normal form of business logic,
not as a special API tier.

## Instance Creation With `^`

Pure creates instances with `^Type(...)`.

```pure
^retail::domain::Customer(
  customerId='C-1001',
  firstName='Ada',
  lastName='Lovelace'
)
```

This is useful for:

- examples
- test fixtures
- embedded values
- local construction inside functions

It is also a useful reminder that values in Pure are modeled explicitly rather than built through
mutable setters.

## Values Are Typed And Shaped At The Same Time

Consider this class:

```pure
Class retail::domain::OrderLine
{
  sku: String[1];
  quantity: Integer[1];
  unitPrice: Decimal[1];
  discount: Decimal[0..1];
}
```

The shape tells you more than a looser host-language object would:

- every line must have a sku
- every line must have a quantity
- every line must have a unit price
- discount is optional and must be handled as such

That is one of the reasons Pure models stay semantically useful downstream.

## Safe Multiplicity Idioms

These helpers matter constantly:

- `isEmpty()`
- `toOne()`
- `first()`
- `last()`
- `size()`

Good examples:

```pure
if($c.email->isEmpty(), |'no email', |$c.email->toOne())
$orders->isEmpty()
$orders->size()
$orders->sortBy(o|$o.placedAt)->last()
```

The main discipline is simple:

- test optional or collection shape before forcing singularity
- use `toOne()` only when the model or logic genuinely guarantees one value

## Dates And Other Literal Values

Common literals look like this:

```pure
'Ada'
42
3.14
3.14d
true
false
%2026-04-23
%2026-04-23T09:30:00+0000
%09:30:00
%latest
```

Two practical reminders:

- strings are single-quoted
- date-like literals, including `StrictTime`, begin with `%`
- `%latest` is a special built-in literal rather than an ordinary date string

## A Compact Example

```pure
###Pure
Class retail::domain::Customer
{
  customerId: String[1];
  firstName: String[1];
  lastName: String[1];
  email: String[0..1];
  loyaltyTier: String[0..1];
  tags: String[*];
}

function retail::rules::emailTarget(c: retail::domain::Customer[1]): String[0..1]
{
  if($c.email->isEmpty(), |[], |$c.email->toOne())
}
```

This is small, but it already shows the core value model:

- shape is explicit in each property
- optional return is handled with `[]`
- business logic is forced to respect multiplicity

## What To Internalize Before Moving On

- In Pure, type and multiplicity belong together.
- Optionality is usually `[0..1]`, not hidden nullability.
- `[]` is a normal way to express no value.
- Collections are part of ordinary business logic.
- Use `toOne()` carefully and only when the logical shape is singular.

# Executable Modeling

Pure is executable because the model is allowed to carry logic directly.

That does not mean every model should become a bag of arbitrary code. It means the language gives
you a disciplined way to express derived meaning, checks, and reusable transformations close to
the domain.

## Derived Property Or Function

This is one of the first modeling choices that matters.

Use a derived property when the result reads like part of the object's meaning:

```pure
Enum retail::reference::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}

Class retail::domain::Customer
{
  firstName: String[1];
  lastName: String[1];
  email: String[0..1];
  loyaltyTier: String[0..1];
  status: retail::reference::CustomerStatus[1];

  fullName()
  {
    $this.firstName + ' ' + $this.lastName
  }: String[1];
}
```

Use a top-level function when the logic is:

- reused across many places
- naturally about more than one object
- better read as a named operation than as a property

```pure
function retail::rules::isPreferred(c: retail::domain::Customer[1]): Boolean[1]
{
  !$c.loyaltyTier->isEmpty()
}
```

The choice is about model readability, not just syntax preference.

## Lambdas Are Normal Modeling Tools

Pure uses lambdas constantly in collection work.

Common forms:

- `|expr`
- `x|expr`
- `{x, y | expr}`

Examples:

```pure
$customers->filter(c|$c.status == retail::reference::CustomerStatus.ACTIVE)
$orders->map(o|$o.orderId)
$numbers->fold(0, {acc, x | $acc + $x})
```

For a modeler, the important point is this:

Pure expects you to think in terms of transformations over typed values, especially collections.

## `let` Keeps Local Logic Readable

`let` binds a local value inside a function or derived property body.

```pure
function retail::rules::displayLabel(c: retail::domain::Customer[1]): String[1]
{
  let name = $c.fullName();
  let tier = if($c.loyaltyTier->isEmpty(), |'Standard', |$c.loyaltyTier->toOne());
  $name + ' [' + $tier + ']'
}
```

Use `let` when it improves clarity by naming an intermediate idea.

Do not use it to imitate imperative step-by-step mutation. It is still expression-oriented logic.

## `if` Is Explicit And Value-Oriented

Pure's `if` returns a value:

```pure
if($flag, |'yes', |'no')
```

That shape matters because optional and conditional modeling often turns into value selection:

```pure
function retail::rules::contactEmail(c: retail::domain::Customer[1]): String[0..1]
{
  if($c.email->isEmpty(), |[], |$c.email->toOne())
}
```

The branches are lambdas because Pure is selecting which expression to evaluate.

## Pipelines Are The Normal Idiom

Collection pipelines are not a special query language bolted onto the model. They are standard
Pure style.

```pure
function retail::rules::activeCustomerLabels
(
  customers: retail::domain::Customer[*]
): String[*]
{
  $customers
    ->filter(c|$c.status == retail::reference::CustomerStatus.ACTIVE)
    ->map(c|$c.fullName())
    ->distinct()
    ->sortBy(x|$x)
}
```

This is the normal mental model:

- start from a typed collection
- filter or transform it
- aggregate or shape it

## The Small Stdlib Surface That Matters Most

For core modeling work, you do not need the entire standard library in your head. You do need a
curated working set.

### Collection Helpers

- `filter`
- `map`
- `find`
- `exists`
- `forAll`
- `groupBy`
- `fold`
- `count`
- `size`
- `isEmpty`
- `distinct`
- `sortBy`
- `sum`
- `min`
- `max`

### String Helpers

- `startsWith`
- `endsWith`
- `contains`
- `substring`
- `joinStrings`
- `toString`

### Numeric And Boolean Helpers

- `+`, `-`, `*`, `/`
- `sum`, `count`, `min`, `max`
- `&&`, `||`, `!`
- comparison operators

### Date Helpers

The basics are enough for this handbook:

- date literals such as `%2026-04-23`
- datetime literals
- simple comparison and access patterns when modeling rules need them

## A Realistic Executable Slice

```pure
###Pure
Enum retail::reference::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}

Class retail::domain::Customer
{
  firstName: String[1];
  lastName: String[1];
  status: retail::reference::CustomerStatus[1];

  fullName()
  {
    $this.firstName + ' ' + $this.lastName
  }: String[1];
}

Class retail::domain::Order
{
  orderId: String[1];
  totalAmount: Decimal[1];
}

function retail::rules::isHighValue(o: retail::domain::Order[1]): Boolean[1]
{
  $o.totalAmount >= 1000.00d
}

function retail::rules::highValueOrderIds
(
  orders: retail::domain::Order[*]
): String[*]
{
  $orders
    ->filter(o|retail::rules::isHighValue($o))
    ->map(o|$o.orderId)
    ->sortBy(id|$id)
}

function retail::rules::statusSummary
(
  customers: retail::domain::Customer[*]
): String[1]
{
  let activeCount =
    $customers->filter(c|$c.status == retail::reference::CustomerStatus.ACTIVE)->count();
  let total = $customers->count();
  'Active customers: ' + $activeCount->toString() + ' of ' + $total->toString()
}
```

This is executable modeling in its intended form:

- small helper functions
- collection pipelines
- explicit typing and multiplicity
- no mutable state
- examples that stay close to the domain slice they operate on

## What This Chapter Is Not Covering

Pure can also support:

- graph fetch
- tabular shaping
- runtime-bound queries using `from()`

Those are real and important, but they are execution-boundary topics rather than core domain
modeling topics. This handbook mentions them only as boundary notes so the main mental model stays
clean.

## What To Internalize Before Moving On

- Pure logic should stay close to meaning, not become imperative host-language code.
- Use derived properties for object meaning and top-level functions for reusable operations.
- Lambdas and pipelines are normal, not advanced.
- A small stdlib working set is enough for most model-level logic.

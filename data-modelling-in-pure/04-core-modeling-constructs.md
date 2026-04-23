# Core Modeling Constructs

Pure has a broad language surface, but core domain modeling relies on a stable, compact set of
constructs:

- classes
- enums
- associations
- inheritance
- derived properties
- constraints
- defaults

If you can use these well, you can express most core domain meaning without dragging in wider
platform concerns.

## Classes

Classes are the main structured domain types.

```pure
Class retail::domain::Customer
{
  customerId: String[1];
  firstName: String[1];
  lastName: String[1];
  status: retail::reference::CustomerStatus[1];
}
```

Nothing is unusual yet, except that multiplicity is explicit and unavoidable.

Good class modeling in Pure follows the same discipline that good modeling follows anywhere:

- strong names
- meaningful boundaries
- explicit cardinality
- separation of stable concepts from transient delivery concerns

## Enums

Enums model controlled vocabularies.

```pure
Enum retail::reference::CustomerStatus
{
  PROSPECT,
  ACTIVE,
  SUSPENDED
}
```

Use enums when the business meaning is a finite controlled set. They work especially well with:

- statuses
- classifications
- channel types
- lifecycle states

## Associations

Associations declare bidirectional links between classes.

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

The important point is not the syntax alone. The important point is that associations express
domain relationships at the model level rather than treating every link as an ad hoc technical
foreign key concept.

Associated properties are then navigable in ordinary downstream logic.

## Inheritance

Inheritance works the way an experienced modeler expects, but it should still be used
deliberately.

```pure
Class retail::domain::Party
{
  externalId: String[1];
}

Class retail::domain::Customer extends retail::domain::Party
{
  loyaltyNumber: String[0..1];
}
```

Inheritance matters in Pure because it affects:

- property availability
- subtype reasoning
- `subType(@Type)` and `cast(@Type)`
- `instanceOf(...)`

Use it where the subtype relationship is real and stable, not just to avoid repeating fields.

## Derived Properties

Derived properties let the model expose business meaning directly on the class.

```pure
Class retail::domain::Customer
{
  firstName: String[1];
  lastName: String[1];

  fullName()
  {
    $this.firstName + ' ' + $this.lastName
  }: String[1];
}
```

Use a derived property when the logic is:

- conceptually part of the object's meaning
- naturally read as a property of the object
- useful in many downstream places

Examples:

- `fullName()`
- `isClosed()`
- `netAmount()`
- `preferredContactLabel()`

When logic feels more like a reusable operation across objects or collections, a top-level
function is usually cleaner.

## Qualified Properties

A qualified property is still a property-like concept, but it takes parameters.

```pure
Enum retail::reference::SynonymType
{
  DISPLAY,
  SEARCH
}

Class retail::domain::ProductSynonym
{
  type: retail::reference::SynonymType[1];
  value: String[1];
}

Class retail::domain::Product
{
  sku: String[1];
  retailSynonyms: retail::domain::ProductSynonym[*];

  synonymByType(type: retail::reference::SynonymType[1])
  {
    $this.retailSynonyms->filter(s|$s.type == $type)
  }: retail::domain::ProductSynonym[*];
}
```

That makes it useful for queries that are still closely attached to the class meaning, for
example:

- a code lookup by type
- a localized label by locale
- a filtered subset by category

Syntactically, it looks like a derived property with parameters. Conceptually, it is best used
when the result still reads like a property of the object, just one that depends on an explicit
qualifier.

Do not overuse this form. If the logic stops feeling like object meaning and starts feeling like
general-purpose computation, move it to a top-level function.

## Constraints

Constraints sit before the property block and express invariants on the class.

```pure
Class retail::domain::Order
[
  positiveTotal: $this.totalAmount > 0
]
{
  orderId: String[1];
  totalAmount: Decimal[1];
}
```

This is a strong modeling feature because the rule lives where the business meaning lives.

Use constraints for truths such as:

- a closed account must have a closure date
- a preferred customer must have a valid tier
- an order total must be positive

Do not use constraints as a substitute for arbitrary runtime workflow logic.

## Defaults

Defaults belong on simple properties.

```pure
Class retail::domain::Customer
{
  status: retail::reference::CustomerStatus[1] = retail::reference::CustomerStatus.PROSPECT;
}
```

Defaults are useful when the model has an obvious baseline semantic state.

Good uses:

- default status
- default retry count
- default lifecycle flag

Bad uses:

- hiding important business choices
- encoding complex logic that belongs in a derived property or helper function

## Putting The Constructs Together

```pure
###Pure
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

  lineAmount()
  {
    $this.quantity * $this.unitPrice
  }: Decimal[1];
}

Class retail::domain::Order
[
  mustHaveLines: $this.lines->size() > 0
]
{
  orderId: String[1];
  status: retail::reference::OrderStatus[1] = retail::reference::OrderStatus.DRAFT;
  lines: retail::domain::OrderLine[1..*];

  totalAmount()
  {
    $this.lines->map(l|$l.lineAmount())->sum()
  }: Decimal[1];
}
```

This example is small, but it shows the intended modeling style:

- enum for controlled vocabulary
- classes for structure
- multiplicity for business shape
- derived properties for meaningful calculations
- constraint for model truth
- default for a stable initial state

## When To Stop

At this point, the model can already say a lot. Resist the urge to push adjacent concerns into
the same chapter of work.

Do not confuse:

- domain model
- store mapping
- execution context
- service exposure

Those concerns will eventually meet, but they should not distort the core model.

## What To Internalize Before Moving On

- Classes, enums, associations, inheritance, constraints, defaults, and derived properties are
  the core modeling toolkit.
- Derived properties express object-level meaning; top-level functions express reusable logic.
- Constraints belong in the model when they are domain invariants.
- Defaults should clarify semantic baseline state, not hide business logic.

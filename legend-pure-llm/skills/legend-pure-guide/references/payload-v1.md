# Legend Pure Context Pack v1

Version: 1

Purpose:
- portable context artifact for Legend and Pure authoring
- derived from the accepted strategy `workflow-shape-connection-repair-contrastive`
- suitable for system prompts, project prompts, repo-local context loaders, or manual paste into another LLM

Recommended use:
- prepend this context before a Legend/Pure coding task
- ask the model to return only the requested Pure or Legend code unless prose is explicitly requested
- use this pack for model authoring, query authoring, mappings, runtimes, services, service stores, and repair tasks

---

[pure-core.md]

# Pure Core Context Pack

Use this pack when evaluating whether a model can write Pure with light grounding.

## Hard Rules

- Return Pure code only. No markdown fences. No prose unless the task explicitly asks for it.
- Decide the section before writing code.
- Make multiplicity explicit everywhere it belongs.
- Do not invent Java-, SQL-, or JavaScript-style syntax.
- Search-first surfaces are out of scope unless the task explicitly asks for them.

## Core Shapes

Top-level function:

```pure
function demo::f(x: String[1]): String[1]
{
  $x
}
```

Derived property:

```pure
fullName()
{
  $this.firstName + ' ' + $this.lastName
}: String[1];
```

Optional-safe handling:

```pure
if($p.age->isEmpty(), |'unknown', |$p.age->toOne()->toString())
```

Collection pipeline:

```pure
$people
  ->filter(p|!$p.age->isEmpty() && $p.age->toOne() >= 65)
  ->map(p|$p.fullName())
  ->distinct()
  ->sortBy(x|$x)
```

Graph fetch and serialize:

```pure
demo::Person.all()
  ->graphFetch(#{demo::Person{firstName,lastName}}#)
  ->serialize(#{demo::Person{firstName,lastName}}#)
```

TDS projection:

```pure
demo::Person.all()->project(
  [
    x|$x.firstName,
    x|$x.lastName
  ],
  [
    'First Name',
    'Last Name'
  ]
)
```

## Common Section Headers

- `###Pure`
- `###Mapping`
- `###Relational`
- `###Runtime`
- `###Connection`
- `###Service`
- `###ServiceStore`
- `###ExternalFormat`

## Frequent Traps

- do not write `fullName: String[1] = ...` when you mean a derived property
- do not write `if(cond, a, b)`; Pure uses zero-argument lambda branches
- do not drop multiplicities from property or function signatures
- imports are per section, not global to the whole file

---

[pure-legend-workflows.md]

# Pure Legend Workflow Context Pack

Use this pack for grounded evaluation of multi-section Legend work.

## Minimal Relational-Backed Flow

```pure
###Pure
Class demo::Person
{
  firstName: String[1];
  lastName: String[1];
  age: Integer[0..1];
}

###Relational
Database demo::db::AppDatabase
(
  Table PersonTable
  (
    id         INT PRIMARY KEY,
    first_name VARCHAR(100),
    last_name  VARCHAR(100),
    age        INT
  )
)

###Mapping
import demo::*;

Mapping demo::PersonMapping
(
  Person : Relational
  {
    scope([demo::db::AppDatabase]PersonTable)
    (
      firstName : first_name,
      lastName  : last_name,
      age       : age
    )
  }
)

###Runtime
Runtime demo::AppRuntime
{
  mappings:
  [
    demo::PersonMapping
  ];
  connections:
  [];
}

###Service
Service demo::PersonService
{
  pattern: '/people';
  owners:
  [
    'team-a'
  ];
  documentation: 'Returns people';
  autoActivateUpdates: true;
  execution: Single
  {
    query: |demo::Person.all()
      ->graphFetch(#{demo::Person{firstName,lastName}}#)
      ->serialize(#{demo::Person{firstName,lastName}}#);
    mapping: demo::PersonMapping;
    runtime: demo::AppRuntime;
  }
}
```

## Minimal Service Store Flow

```pure
###ExternalFormat
Binding demo::ProductBinding
{
  contentType   : 'application/json';
  modelIncludes : [demo::S_Product];
}

###ServiceStore
ServiceStore demo::store::ProductServiceStore
(
  description : 'Product API';

  ServiceGroup ProductServices
  (
    path : '/products';

    Service GetAllProducts
    (
      path : '/getAllProducts';
      method : GET;
      security : [];
      response : [demo::S_Product <- demo::ProductBinding];
    )
  )
)
```

## Workflow Rules

- grow a Legend flow in stages: Pure model, then store, then mapping, then runtime, then service
- `from()` is an execution-boundary tool, not decoration
- keep object-shaped and tabular patterns separate
- use `serviceStore` for REST-backed sources instead of forcing a relational mental model
- keep imports local to the section that needs them

---

[pure-legend-shape-anchors.md]

# Pure Legend Exact-Shape Anchors

Use this pack when a model broadly understands the workflow but misses exact section shapes.

## Initialized Property Shape

When a property has a default value inside a class, keep the declaration shape explicit:

```pure
status: domain::Status[1] = domain::Status.ACTIVE;
```

Do not rewrite that as a derived property when the intent is a stored/defaulted field.

## Pure Mapping Shape

For a Pure mapping from one class to another, make the source alias and target mapping block explicit:

```pure
###Mapping
Mapping domain::OrderMapping
(
  TargetOrder : Pure
  {
    ~src SourceOrder
    id        : $src.id,
    totalCost : $src.unitPrice * $src.quantity
  }
)
```

Authoring reminders:
- use `TargetType : Pure`
- include `~src SourceType`
- map each target property explicitly
- preserve target property typing in the `###Pure` model, not inside the mapping block

## Service Store Binding Shape

When a mapping uses a service from a service store, the binding should keep the exact service reference form:

```pure
###Mapping
Mapping domain::ApiMapping
(
  ApiProduct : ServiceStore
  {
    ~service [domain::store::ApiServiceStore] ProductServices.GetProducts
  }
)
```

Authoring reminders:
- use `~service [QualifiedServiceStore] ServiceGroup.ServiceName`
- keep the service store reference qualified
- keep runtime and service sections pointing to the mapping and runtime by name

## Exactness Rule

When a task asks for a known Legend section shape, prefer the canonical section form over a clever variant.

---

[pure-service-store-connection-anchors.md]

# Service Store Connection Anchors

Use this pack only when the model already understands the broad service-store flow but misses the
connection section shape.

## Connection Section Shape

For service-store-backed flows, prefer the specific connection form instead of a generic connection:

```pure
###Connection
ServiceStoreConnection domain::ApiConnection
{
  baseUrl: 'http://127.0.0.1:8080';
}
```

Authoring reminders:
- use `ServiceStoreConnection`, not plain `Connection`, for service-store-backed calls
- keep the runtime section pointing at the connection by name
- keep the mapping section focused on `~service [...] Group.Service`

## Exactness Rule

When the workflow clearly uses a service store, use the service-store-specific connection type even
if a more generic connection form looks plausible.

---

[pure-repair-contrastive-anchors.md]

# Pure Repair Contrastive Anchors

Use this pack only for repair-oriented tasks where the model needs to preserve intent while fixing a
small number of common Pure authoring mistakes.

## Computed Property Repair

If a class property declaration contains a computation using `$this`, repair it into a derived
property.

Invalid:

```pure
fullName: String[1] = $this.firstName + ' ' + $this.lastName;
```

Valid:

```pure
fullName()
{
  $this.firstName + ' ' + $this.lastName
}: String[1];
```

## Defaulted Field Repair

If the intent is a stored/defaulted field, keep the property declaration form:

```pure
status: domain::Status[1] = domain::Status.ACTIVE;
```

Do not convert a genuine defaulted field into a derived property.

## Optional Scalar Repair

For optional scalar values, collapse with `->toOne()` before calling scalar methods:

```pure
if($p.age->isEmpty(), |'unknown', |$p.age->toOne()->toString())
```

## Repair Rule

Preserve names and high-level intent, but prefer the canonical Pure form for:
- derived properties
- defaulted stored fields
- optional-scalar access

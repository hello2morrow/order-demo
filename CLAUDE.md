# order-demo

A deliberately small Spring Boot REST API (orders, customers, products) whose only purpose is to
**compare Sonargraph's architecture DSL with ArchUnit**. The business logic is trivial on purpose;
the interesting part is the architecture and how hard it is to enforce it with ArchUnit.

## Tech stack

- Java (compiled for release 21), Spring Boot 4 (`spring-boot-starter-webmvc`), Maven
- Persistence: plain CSV files in `data/` (no database)
- Tests: JUnit 5, AssertJ, ArchUnit 1.4

## Build & run

```bash
mvn test                      # functional tests + ArchUnit architecture tests
mvn spring-boot:run           # starts on http://localhost:8080, reads/writes ./data/*.csv
```

The data directory is configured with `demo.data-dir` (`src/main/resources/application.properties`).
Tests use a temporary directory, so they never touch `data/`.

### REST API

| Method | Path                   | Body                                         |
|--------|------------------------|----------------------------------------------|
| GET    | `/api/customers`       |                                              |
| GET    | `/api/customers/{id}`  |                                              |
| POST   | `/api/customers`       | `{"name": "...", "email": "..."}`            |
| GET    | `/api/products`        |                                              |
| GET    | `/api/products/{id}`   |                                              |
| POST   | `/api/products`        | `{"name": "...", "price": 9.99}`             |
| GET    | `/api/orders`          |                                              |
| GET    | `/api/orders/{id}`     | (returns order with customer and product)    |
| POST   | `/api/orders`          | `{"customerId": 1, "productId": 2, "quantity": 3}` |

## Intended architecture

```
com.example.demo
├── OrderDemoApplication          (Spring Boot entry point, outside all domains)
├── order      ──uses──▶ customer, product
│   ├── service       OrderService (API), OrderServiceImpl, OrderRestService (@RestController)
│   ├── controller    OrderController  – all business logic
│   ├── persistence   OrderRepository  – orders.csv
│   └── model         Order, OrderDetails, OrderNotFoundException
├── customer   (same 4 layers, uses no other domain)
└── product    (same 4 layers, uses no other domain)
```

Rules:

1. **Domains**: `order`, `customer`, `product`, each with its own root package.
2. **Layers per domain** (top to bottom): `service` → `controller` → `persistence`, plus `model`.
   - Every layer may use `model`.
   - Otherwise a layer may only use the layer *directly* beneath it (no skipping, no upward calls).
3. **Domain dependencies**: `order` may use `customer` and `product`. `customer` and `product` must not
   use any other domain.
4. **Visibility**: a domain exposes only its `service` and `model` layers to other domains.
   `controller` and `persistence` are internal.
5. **Service vs. controller**: the `service` layer only contains the accessible services (Java service
   interfaces + REST endpoints) and delegates everything. **All logic lives in `controller`.**
6. **Cross-domain calls** must go from the `controller` layer of the calling domain to the `service`
   layer of the target domain (e.g. `OrderController` → `CustomerService`).

Note the naming: in this project "Controller" means the business-logic layer, *not* Spring MVC
controllers. The `@RestController` classes are called `*RestService` and live in the `service` layer.
Service implementations and REST endpoints are package-private; only the `*Service` interfaces are
public API.

When changing code, keep these rules intact — `mvn test` fails on any violation.

## ArchUnit implementation (`src/test/java/com/example/demo/architecture`)

Two alternative encodings of the same architecture:

- **`ArchitectureTest`** – one `layeredArchitecture()` per domain (via a helper method) plus
  hand-written rules for domain dependencies, visibility, controller→foreign-service calls and a
  completeness rule. 10 rules in total.
- **`FlatLayeredArchitectureTest`** – a single `layeredArchitecture()` with 12 layers
  (domain × layer) and an explicit access list for each of them.

`src/test/resources/archunit.properties` disables resolving JDK classes from the classpath, which
otherwise floods the log with "Unsupported class file major version" warnings on very new JDKs.

### Why this is awkward in ArchUnit (talking points for the comparison)

- **No nesting.** ArchUnit only knows flat package sets. The 2-dimensional domain × layer structure
  must be flattened, either into several independent rules (approach 1) or into 12 layers (approach 2).
- **No reusable templates.** The layer pattern can't be declared once and applied to each domain;
  it is either copy-pasted (approach 2) or wrapped in Java helper code (approach 1).
- **No concept of exposed/hidden parts.** "Only service and model are visible" has to be expressed
  as negative rules ("nobody outside customer may touch customer.controller/persistence") or encoded
  implicitly in access lists. Adding a new layer silently makes it visible.
- **Cross-cutting rules.** `consideringOnlyDependenciesInLayers()` is required so that per-domain
  layer rules ignore legitimate cross-domain dependencies — which also makes them blind to
  cross-domain violations. Rule 6 therefore needs yet another rule mixing both dimensions.
- **Quadratic growth.** Domain rules are pairwise; a new domain means new rules for every existing one.
- **Silent gaps.** Package patterns that match nothing don't fail, and classes outside all layers are
  ignored. Approach 1 needs an extra "every class belongs to a layer" rule; approach 2 doesn't catch
  e.g. a new `order.util` package at all.
- **Intent is lost.** Especially in approach 2, statements like "order may use customer" are not
  written anywhere; they only emerge from the access lists.

Verified: injecting a service→foreign-service call, a service→persistence skip, a use of a foreign
`controller`, a customer→product dependency and an unassigned `order.util` package makes
`ArchitectureTest` report each one; `FlatLayeredArchitectureTest` misses the unassigned package.

## Sonargraph implementation (`OrderDemo.sonargraph/Architecture`)

The same architecture in the Sonargraph architecture DSL, two short files:

- **`layering.arc`** – the layer pattern, written once and applied to every domain with
  `apply "layering"`. `strict` gives "only the next layer down", `public` Model is usable by all
  layers above it, `exposed` makes Service and Model addressable from other domains, and `hidden`
  keeps Controller and Persistence out of the domain's default interface.
- **`domains.arc`** – the three domain artifacts plus the connection scheme `DomainToDomain`, which
  states once how the layers of a source domain may use a target domain (Controller → Service and
  Model; every other layer → Model only). `connect to Customer, Product using DomainToDomain` is the
  only cross-domain statement. `customer` and `product` have no `connect`, so they can use nothing.

Component filter names have the form `order-demo/com/example/demo/<domain>/<layer>/<Type>` (module
name from `zugel.json`). `OrderDemoApplication` belongs to the top artifact `App`, which may use what
the domains expose (Service and Model) but cannot be used by them.

## Architecture rules (enforced by the zugel MCP server)

This project's design rules live in its .arc files. The `zugel` MCP server (configured in
`.mcp.json`, launcher in `.mcp/`, project setup in `zugel.json`) parses the sources, computes the
violations and dependency cycles, and is the only thing that can see them.
`.mcp.json` and `.mcp/zugel-launcher.jar` are not in git (license key, proprietary launcher): copy
`.mcp.json.example` to `.mcp.json`, insert your activation code and put the launcher jar into `.mcp/`.

- After ANY source change, call `rescan_sources` and confirm the diff shows `addedViolationsByArcFile`
  empty and no rise in `componentCyclicity` or `packageCyclicity`. A green build and green tests do NOT
  establish this -- they cannot see the architecture. The task is not done until a rescan says so.
- Before writing a new dependency across domain or layer boundaries, call `check_proposed_dependency`.
  On a DENIED_* verdict do not write it: find a legal target, or say so and let me decide.
- Never edit an .arc file to make a violation go away.
- For "who uses X", "what breaks if I change X" or "why does A depend on B", call `query_dependencies` /
  `trace_dependency` -- not grep.
- `zugel.json` lists the Maven compile classpath explicitly. After changing dependencies in `pom.xml`,
  regenerate it (e.g. with the `generate_config` tool) and `reload_all`.

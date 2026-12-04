# order-demo: Sonargraph architecture DSL vs. ArchUnit

A small Spring Boot REST API (orders, customers, products) with a clearly defined architecture. The
same architecture rules are enforced twice, once with [ArchUnit](https://www.archunit.org/) tests and
once with the [Sonargraph](https://www.hello2morrow.com/products/sonargraph) architecture DSL, so
the two approaches can be compared side by side.

The business logic is trivial on purpose. What matters is the architecture and how much effort it
takes to describe it.

## The architecture

```
com.example.demo
├── OrderDemoApplication   (App: may use what the domains expose)
├── order     ──uses──▶ customer, product
│   ├── service       accessible services: service interfaces + REST endpoints, no logic
│   ├── controller    all business logic
│   ├── persistence   CSV storage
│   └── model         entities
├── customer  (same 4 layers, uses no other domain)
└── product   (same 4 layers, uses no other domain)
```

1. Three domains, each in its own root package, each with the same four layers.
2. Every layer may use `model`; otherwise a layer may only use the layer directly beneath it
   (`service` → `controller` → `persistence`).
3. `order` may use `customer` and `product`; `customer` and `product` may not use any other domain.
4. A domain only exposes its `service` and `model` layers to other domains.
5. Cross-domain calls go from the caller's `controller` layer to the target's `service` layer
   (e.g. `OrderController` → `CustomerService`).

"Controller" here means the business-logic layer, not a Spring MVC controller. The `@RestController`
classes are named `*RestService` and live in the `service` layer.

## The comparison

### Sonargraph: [`OrderDemo.sonargraph/Architecture`](OrderDemo.sonargraph/Architecture)

The layer pattern is written once in [`layering.arc`](OrderDemo.sonargraph/Architecture/layering.arc)
and applied to every domain:

```
exposed strict artifact Service      { include "**/service/**" }
hidden strict artifact Controller    { include "**/controller/**" }
hidden artifact Persistence          { include "**/persistence/**" }
exposed public artifact Model        { include "**/model/**" }
```

How one domain may use another is stated once as a connection scheme in
[`domains.arc`](OrderDemo.sonargraph/Architecture/domains.arc):

```
connection-scheme DomainToDomain
{
    connect Service to target.Model
    connect Controller to target.Service, target.Model
    connect Persistence to target.Model
    connect Model to target.Model
}

artifact Order
{
    include "order-demo/com/example/demo/order/**"
    apply "layering"
    connect to Customer, Product using DomainToDomain
}
```

`Customer` and `Product` are declared the same way, just without a `connect`, so they can't use
anything outside themselves.

### ArchUnit: [`src/test/java/.../architecture`](src/test/java/com/example/demo/architecture)

ArchUnit has no nested artifacts, no reusable layer templates and no notion of exposed or hidden
parts, so the two-dimensional domain × layer structure has to be flattened. The repository contains
two variants:

- [`ArchitectureTest`](src/test/java/com/example/demo/architecture/ArchitectureTest.java): one
  `layeredArchitecture()` per domain plus hand-written rules for domain dependencies, visibility,
  controller-to-foreign-service calls and completeness (10 rules).
- [`FlatLayeredArchitectureTest`](src/test/java/com/example/demo/architecture/FlatLayeredArchitectureTest.java):
  a single layered architecture with 12 layers (domain × layer) and an explicit access list for each.

Main pain points with ArchUnit:

- **No templates.** The layer pattern is copy-pasted per domain or hidden in Java helper code.
- **No exposed/hidden concept.** "Only service and model are visible" becomes negative rules, and a
  newly added layer is silently visible.
- **Rules interfere.** Per-domain layer rules must ignore cross-domain dependencies
  (`consideringOnlyDependenciesInLayers()`), which makes them blind to cross-domain violations, so
  "cross-domain calls start in the controller" needs yet another rule.
- **Quadratic growth.** Domain rules are pairwise, so every new domain needs rules against every
  existing one.
- **Silent gaps.** Patterns that match nothing don't fail and classes outside all layers are ignored.
  An extra "every class belongs to a layer" rule is needed. The flat variant doesn't catch a new
  `order.util` package at all.
- **Intent is lost.** In the flat variant, "order may use customer" isn't written anywhere; it only
  follows from the access lists.

## Build and run

Requires a JDK 21+ and Maven.

```bash
mvn test              # functional tests + ArchUnit architecture tests
mvn spring-boot:run   # http://localhost:8080, data in ./data/*.csv
```

| Method | Path | Body |
|--------|------|------|
| GET / POST | `/api/customers` | `{"name": "...", "email": "..."}` |
| GET / POST | `/api/products` | `{"name": "...", "price": 9.99}` |
| GET / POST | `/api/orders` | `{"customerId": 1, "productId": 2, "quantity": 3}` |
| GET | `/api/{customers,products,orders}/{id}` | |

To check the Sonargraph rules, open `OrderDemo.sonargraph` in Sonargraph, or use zugel (see below).

## Setting up Zügel

zugel is an MCP server from hello2morrow that gives coding agents such as Claude Code the same
architecture checks: it parses the sources, evaluates the `.arc` rules and reports violations and
dependency cycles, and agents can ask it whether a dependency is allowed before writing it. See
[First steps with Zügel](https://blog.hello2morrow.com/2026/09/first-steps-with-zugel/) for how to
get the launcher and an activation code.

This repository already contains the project configuration in [`zugel.json`](zugel.json) (module,
source root, classpath and the `.arc` file to load). To use it:

1. Put `zugel-launcher.jar` into a `.mcp/` folder in the project root.
2. Copy `.mcp.json.example` to `.mcp.json` and replace `XXXX-XXXX-XXXX-XXXX` with your activation
   code. Both `.mcp/` and `.mcp.json` are git-ignored.
3. Start a new Claude Code session in the project folder. It picks up the `zugel` server from
   `.mcp.json` (approve it when asked).

`zugel.json` lists the Maven compile classpath explicitly (as `~/.m2/...` paths). After changing
dependencies in `pom.xml`, run `mvn dependency:resolve` and let the agent regenerate the file with
zugel's `generate_config` tool.

More details, including working notes for coding agents, are in [CLAUDE.md](CLAUDE.md).

// Order demo: three domains, each layered the same way (see layering.arc).
//
// order may use customer and product; customer and product use no other domain.
// Other domains only see Service and Model. Cross-domain service calls must start in the
// Controller layer; every layer may use the Model of a domain it is connected to.

connection-scheme DomainToDomain
{
    connect Service to target.Model
    connect Controller to target.Service, target.Model
    connect Persistence to target.Model
    connect Model to target.Model
}

// Spring Boot application class(es) in the root package, on top of all domains.
// May use what the domains expose (Service and Model), never their hidden layers.
artifact App
{
    include "order-demo/com/example/demo/*"

    connect to Order, Customer, Product
}

artifact Order
{
    include "order-demo/com/example/demo/order/**"

    apply "layering"

    connect to Customer, Product using DomainToDomain
}

artifact Customer
{
    include "order-demo/com/example/demo/customer/**"

    apply "layering"
}

artifact Product
{
    include "order-demo/com/example/demo/product/**"

    apply "layering"
}

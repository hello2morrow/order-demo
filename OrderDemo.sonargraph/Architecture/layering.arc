// Layers of a single domain, applied to every domain via apply "layering".
//
//   Service      accessible services (service interfaces + REST endpoints), no logic
//   Controller   all business logic
//   Persistence  CSV storage
//   Model        entities, may be used by every layer
//
// "strict": a layer may only use the sibling directly beneath it.
// "public": Model can be used by all siblings defined above it.
// "exposed": Service and Model can be addressed from outside the domain (Order.Service, ...).
// "hidden": Controller and Persistence are not part of the domain's default interface.

exposed strict artifact Service
{
    include "**/service/**"
}

hidden strict artifact Controller
{
    include "**/controller/**"
}

hidden artifact Persistence
{
    include "**/persistence/**"
}

exposed public artifact Model
{
    include "**/model/**"
}

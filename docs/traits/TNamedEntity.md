# TNamedEntity

## Purpose

Gives an entity a name. Famix comment on the property: "Basic name of the
entity, not full reference" (the simple name, not a qualified one).

## Used by

- [NamedEntity](../entities/NamedEntity.md) (directly), hence all its
  subclasses (`ContainerEntity`, `Variable` and their subclasses).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| name | String | one | | | | Basic name of the entity, not its full reference (default nil). |

## Open questions

None.

# TEnumValue

## Purpose

A value defined in an enum. These are attributes of enums with default values.

## In Java

An enum constant (JLS 8.9.1), see [EnumValue](../entities/EnumValue.md).

```java
enum Color { RED, GREEN }   // RED and GREEN
```

## Used by

[EnumValue](../entities/EnumValue.md).

## Properties

Extends [TStructuralEntity](TStructuralEntity.md), which gives it `name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentEnum | [TWithEnumValues](TWithEnumValues.md) | one | enumValues | | yes | The enum declaring this value. |

## Open questions

None.

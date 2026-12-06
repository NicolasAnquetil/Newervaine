# Import

## Purpose

An import association: an entity (the importing entity) imports another one
(the imported entity).

## In Java

An import declaration (JLS 7.5), at the top of a compilation unit, after the
package declaration.

```java
package p;
import java.util.List;                  // single-type import (JLS 7.5.1)
import java.util.*;                     // type-import-on-demand (7.5.2)
import static java.lang.Math.abs;       // single-static-import (7.5.3)
import static java.lang.Math.*;         // static-import-on-demand (7.5.4)
class A { }
```

Famix describes the ends only: `importingEntity` is a `TWithImports` (`Class`,
`Enum`, `Interface`) and `importedEntity` a `TImportable` (`Class`, `Enum`,
`Interface`, `Method`, `Package`). The metamodel has no property for `static` nor for the
on-demand form (`*`), and `Attribute` is not a `TImportable`. The metamodel
has no compilation-unit entity: imports belong to the importing `Class`,
`Enum` or `Interface` (`TWithImports`). `java.lang` is implicitly imported by every compilation unit
(JLS 7.3); that is not an import declaration.

When a file declares several top-level types, each import declaration of the
file gives one Import per top-level type, with that type as
`importingEntity` (decision on #18).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TImport](../traits/TImport.md).
- Subclasses: none.

## Properties

Properties `Import` declares itself, with no trait: none. All of its
properties come from traits.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TImport](../traits/TImport.md): `importingEntity` (one
[TWithImports](../traits/TWithImports.md), opposite `imports`: the importing
entity), `importedEntity` (one [TImportable](../traits/TImportable.md),
opposite `incomingImports`: the imported entity).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`, opposite
`previous`, derived), `previous` (one `TAssociation`, opposite `next`):
neighbours in an ordered collection of associations (currently not
supported by the Moose importer).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.

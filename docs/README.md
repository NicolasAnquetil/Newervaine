# FamixJava documentation

Purpose: describe the FamixJava metamodel precisely enough that someone can
later write a Java to FamixJava parser (Java source in, FamixJava model out)
from these pages alone, without reading any existing importer. Phase 1 documents
the metamodel, not the parser; parser decisions are kept apart in
"Notes for the parser" sections.

## How to read

- Start with the entity you need (`entities/<Name>.md`): what it represents,
  which Java element it stands for, its properties.
- Follow the links to trait pages (`traits/<TName>.md`) for inherited
  properties. A property is documented once, on the page that declares it
  (an entity page, or the trait page); other pages link to it.
- `metamodel.md` / `metamodel.json` are the generated inventory (do not edit):
  the checklist of every property. Pages are written against it.
- "Open questions" sections list what the sources do not settle; they are
  decisions for the maintainers, not guesses.

## Layout

| Path | Content |
|---|---|
| `entities/<Name>.md` | one page per FamixJava entity (concrete model class) |
| `traits/<TName>.md` | one page per trait |
| `metamodel.md`, `metamodel.json` | generated inventory (entities, traits, properties) |

Sources: structure (properties, types, opposites, flags) from the VerveineJ
metamodel classes; meaning from the Famix (Pharo) class and trait comments;
Java semantics from the Java Language Specification (JLS).

## Entity page template

````markdown
# <Name>

## Purpose
What the entity represents (from the Famix comment).

## In Java
Which Java program element it represents, with a short Java example; what it
does not represent when a look-alike exists. Descriptive, one or two lines.

## Hierarchy
- Superclass: `<Super>` (link)
- Traits: direct traits, linked
- Subclasses: ... or none

## Properties
Own and redeclared properties (those with no trait, or whose declaration
the entity repeats):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties
Grouped by trait (or superclass), each group linking to its page; one line
of meaning per property, no full copy.

## Notes for the parser
Optional, short: decisions already known about how a parser builds it. Not a
specification.

## Open questions
Only about the metamodel itself: unclear meaning, contradictions in the sources.
````

## Trait page template

````markdown
# <TName>

## Purpose
What the trait adds to an entity (from the Famix trait comment).

## Used by
Entities implementing the trait (directly or via a super-trait).

## Properties
| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Notes for the parser
Optional.

## Open questions
Only about the metamodel itself.
````

## Glossary

- **Entity**: a concrete FamixJava class of the model (`Attribute`, `Method`,
  ...). A parser creates entities. Famix: every fact in the source is a
  sourced entity.
- **Trait**: a reusable set of properties (a Famix trait, `T...`) composed
  into entities; it carries no instances of its own. A trait may extend
  other traits.
- **Property**: a named slot of an entity or trait, with a type and a
  multiplicity. Either a primitive (`Boolean`, `Number`, `String`) or a
  relation to other entities.
- **Association**: an entity that links two other entities and has its own
  properties (`Access`, `Inheritance`, `Reference`, `Invocation`,
  `EntityTyping`...). Trait `TAssociation`.
- **Opposite**: the property at the other end of a relation. Setting one
  side updates the other: `Attribute.parentType` <-> `Type.attributes`.
  A parser must leave both sides consistent.
- **Multiplicity**: `one` (single value or nil) or `many` (collection).
- **Container / parent**: property flagged `container` in the metamodel: the
  entity that owns this one (`Attribute.parentType`). Its opposite is the
  owner's collection of children.
- **Derived**: property flagged `derived`: computed from other state (a
  metric) or the automatic opposite side of a stored property. A parser sets
  the non-derived side of a relation and ignores derived metrics, unless a page
  says otherwise.
- **Stub**: `isStub` (trait `TCanBeStub`): an entity known to exist because
  it is used, but not declared in the analysed source code (for example, a
  class or field of a library). The parser side is in Notes for the parser.
- **Source anchor**: `sourceAnchor`: a `SourceAnchor` entity linking an
  entity to its location in the source code (`SourceAnchor.element` is the
  opposite).
- **mooseName**: the fully qualified name used to identify an entity in the
  model; for an attribute, the parent type's mooseName, a dot, then the name
  (`mooseNameOn:` of `FamixTAttribute`).
- **Declared in / from trait**: in `metamodel.md`, the entity or trait that
  declares a property.
- **Open question**: a point about the metamodel itself (unclear meaning,
  contradiction in the sources) that the sources do not settle.

## Notes for the parser

Decisions collected for phase 2 (the parser, #19). They are not part of the
metamodel description; pages repeat only what is specific to them.

- **Stubs**: an entity (attribute, method, class, package...) that is used
  but not declared in the analysed sources is created with `isStub = true`.
  If its parent can be deduced (the declaring type of an accessed field, the
  package of a referenced class), the parent is created too and marked stub;
  if not, the stub has no parent.
- **Source anchors** are created by the parser (even though `sourceAnchor` is
  flagged derived on the entity side; the stored side is
  `SourceAnchor.element`). Source text is never stored: `sourceText` is
  computed from the anchor.
- **Records** are out of scope: they need to be added to Famix first; no
  mapping yet.
- **Initialisers**: code executed by field initialisers (accesses,
  invocations...) belongs to a fake method named `<Initializer>`, an
  `Initializer` entity.

## Pages

Pilot: [Attribute](entities/Attribute.md), [TAttribute](traits/TAttribute.md).

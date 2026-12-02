# FamixJava documentation

Purpose: describe the FamixJava metamodel precisely enough that someone can
later write a Java to FamixJava parser (Java source in, FamixJava model out)
from these pages alone, without reading any existing importer. Phase 1 documents
the metamodel, not the parser.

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
| `traits/<TName>.md` | one page per trait used by FamixJava entities |
| `metamodel.md`, `metamodel.json` | generated inventory (entities, traits, properties) |
| `metrics.md` | every metric property: stored or derived, with its Famix definition |
| `examples/` | [worked examples](examples/README.md): small Java programs with the expected FamixJava model |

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
Properties the entity declares itself, from no trait. Properties it
redeclares from a trait are documented on the trait page and listed under
Inherited properties.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties
Grouped by trait (or superclass), each group linking to its page; one line
of meaning per property, no full copy.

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

## Open questions
Only about the metamodel itself.
````

## Glossary

- **Entity**: a concrete FamixJava class of the model (`Attribute`, `Method`,
  ...). Famix: every fact in the source is a
  sourced entity.
- **Trait**: a reusable set of properties (a Famix trait, `T...`) composed
  into entities; it carries no instances of its own. A trait may extend
  other traits.
- **Abstract entity / trait**: traits (like interfaces) and abstract entities
  (`Entity`, `SourcedEntity`, `NamedEntity`, `ContainerEntity`, `Variable`,
  `SourceAnchor`...) are never instantiated directly: only concrete entities
  appear in a model. Pages say "Abstract" in their Purpose.
- **Property**: a named slot of an entity or trait, with a type and a
  multiplicity. Either a primitive (`Boolean`, `Number`, `String`) or a
  relation to other entities.
- **Association**: an entity that links two other entities and has its own
  properties (`Access`, `Inheritance`, `Reference`, `Invocation`,
  `EntityTyping`...). Trait `TAssociation`.
- **Opposite**: the property at the other end of a relation. Setting one
  side updates the other: `Attribute.parentType` <-> `Type.attributes`.
  Both sides always agree.
- **Multiplicity**: `one` (single value or nil) or `many` (collection).
- **Container / parent**: property flagged `container` in the metamodel: the
  entity that owns this one (`Attribute.parentType`). Its opposite is the
  owner's collection of children.
- **Derived**: property flagged `derived`: computed from other state (a
  metric) or the automatic opposite side of a stored property. Derived
  properties are computed from the model, never set when building it. When
  Famix does not define one, the page says "derived; no Famix comment".
- **Stub**: `isStub` (trait `TCanBeStub`): an entity known to exist because
  it is used, but not declared in the analysed source code (for example, a
  class or field of a library).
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

## Pages

Variables: [Variable](entities/Variable.md), [Attribute](entities/Attribute.md), [Parameter](entities/Parameter.md), [LocalVariable](entities/LocalVariable.md), [EnumValue](entities/EnumValue.md), [ImplicitVariable](entities/ImplicitVariable.md), [UnknownVariable](entities/UnknownVariable.md); traits [TStructuralEntity](traits/TStructuralEntity.md), [TAttribute](traits/TAttribute.md), [TParameter](traits/TParameter.md), [TLocalVariable](traits/TLocalVariable.md), [TEnumValue](traits/TEnumValue.md), [TImplicitVariable](traits/TImplicitVariable.md), [TUnknownVariable](traits/TUnknownVariable.md), [TAccessible](traits/TAccessible.md).

Behaviour associations: [Access](entities/Access.md), [Invocation](entities/Invocation.md), [Reference](entities/Reference.md); traits [TAccess](traits/TAccess.md), [TInvocation](traits/TInvocation.md), [TReference](traits/TReference.md), [TReferenceable](traits/TReferenceable.md), [TInvocationsReceiver](traits/TInvocationsReceiver.md).

Generics: [TypeParameter](entities/TypeParameter.md), [Wildcard](entities/Wildcard.md), [ParametricClass](entities/ParametricClass.md), [ParametricInterface](entities/ParametricInterface.md), [ParametricMethod](entities/ParametricMethod.md), [Concretization](entities/Concretization.md), [ParametricEntityTyping](entities/ParametricEntityTyping.md), [ParametricImplementation](entities/ParametricImplementation.md), [ParametricInheritance](entities/ParametricInheritance.md), [ParametricInvocation](entities/ParametricInvocation.md), [ParametricReference](entities/ParametricReference.md); traits [TParametricEntity](traits/TParametricEntity.md), [TParametricAssociation](traits/TParametricAssociation.md), [TConcretization](traits/TConcretization.md), [TTypeParameter](traits/TTypeParameter.md), [TTypeArgument](traits/TTypeArgument.md), [TBound](traits/TBound.md), [TBounded](traits/TBounded.md).

Metrics: [metrics](metrics.md); traits [TClassMetrics](traits/TClassMetrics.md), [TMethodMetrics](traits/TMethodMetrics.md), [TLCOMMetrics](traits/TLCOMMetrics.md).

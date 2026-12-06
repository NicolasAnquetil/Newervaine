# IndexedFileAnchor

## Purpose

An anchor that connects an entity to a file, through a path relative to the root of the analysed project ([TFileAnchor](../traits/TFileAnchor.md)), and designates a part of it by start and end positions in bytes ([TIndexedFileNavigation](../traits/TIndexedFileNavigation.md)).

## In Java

A `.java` file (`fileName`, relative to the root of the analysed project,
with its `encoding`, always set, `UTF-8` by default) and the range (`startPos` to `endPos`, in bytes, the
first byte being 1, `endPos` being the last byte of the element) occupied by the element in that file.

```java
// file p/A.java
class A { int f; }   // Class A: fileName 'p/A.java'; Attribute f: same file, a sub-range
```

The range an anchor covers (decision on #18):

- A declaration: from its first modifier or annotation (else its first
  token) to its last byte, the closing `}` or `;` included.
- A parameter: from its type to its name.
- A type parameter: from its name to the end of its bound.
- A local variable: from its type to the end of its initializer, without
  the `;`.

Associations have an anchor too:

- An Access: the name of the variable where it is used (`x` in `x = 1`).
- An Invocation: from the receiver to the closing `)` (`a.foo(1)`); for an
  instance creation `new X()`, the class name `X`, the same range as its
  Reference.
- An EntityTyping: the type as written (`List<String>`).
- An Inheritance or an Implementation: the type after `extends` or
  `implements` as written, type arguments included (`Box<Integer>`).
- A Concretization: its type argument (`Integer` in `Box<Integer>`).
- A Reference: the type name as written (`Foo` in `Foo.class`).
- An Import: the whole `import …;` declaration.

## Hierarchy

- Superclass: [SourceAnchor](SourceAnchor.md).
- Traits: [TIndexedFileNavigation](../traits/TIndexedFileNavigation.md)
  (extends [TFileAnchor](../traits/TFileAnchor.md)).
- Subclasses: none.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared: all properties come from traits.

## Inherited properties

- [TFileAnchor](../traits/TFileAnchor.md): `fileName` (path of the source
  file, relative to the project root), `encoding` (encoding of the file), `correspondingFile` (not used in
  FamixJava).
- [TIndexedFileNavigation](../traits/TIndexedFileNavigation.md): `startPos`,
  `endPos` (start and stop position in the source).
- [TSourceAnchor](../traits/TSourceAnchor.md) (through
  [SourceAnchor](SourceAnchor.md)): `element` (opposite `sourceAnchor`),
  `lineCount` (derived).

## Open questions

None.

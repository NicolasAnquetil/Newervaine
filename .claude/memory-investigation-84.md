# Memory use vs VerveineJ (#84): state on 2026-12-10

Question: Newervaine as fast as VerveineJ but ~2x the memory. Why?

## Branches and issues (project NicolasAnquetil #6)

| Issue | Branch | Base | State | Card |
|---|---|---|---|---|
| #87 `--anchor assoc\|entity` | `87-anchor-option` | main | pushed, **no PR (user said not to open it)** | In review |
| #86 deferred associations keep values only | `86-release-units` | `87-anchor-option` | pushed, no PR | In progress |
| #85 stream the writer (`OrderedExporter`) | `85-stream-writer` | main | pushed, no PR | In progress |

A PR for #86 would include #87's commit until #87 is merged.

## Findings

- The writer was the main cause: `SerialOrderClient` buffered every print event (60M lambdas). Fixed by #85: Fame's
  `RepositoryVisitor` (FameJava d6ebd19) rewritten to walk `getElements()` in insertion order (= id order) and stream.
- Parsing: JDT keeps every DOM AST until the end of the `createASTs` batch (shared `BindingTables`), for VerveineJ too.
  Newervaine's own retention was the `SourceAnchors` held by deferred lambdas: fixed by #86 (~8% of live heap on Fineract).
- Newervaine has 34% more elements than VerveineJ `-anchor assoc` on iDempiere (4.19M vs 3.14M): Access 667k vs 189k
  (cause not verified; guess: VerveineJ skips local/parameter accesses unless `-alllocals`), anchors +615k,
  Imports 43k (VerveineJ makes none).
- Fame `Repository.add` instantiates the lazy multivalued collections: ~5x the size of the entity (same in VerveineJ).
- Possible next steps: parse in batches of N files (bounds JDT retention, costs re-resolution); check the Access count;
  Fame's own `elements` HashSet duplicates `OrderedRepository.inOrder`.

## iDempiere numbers (live heap after forced GC every 5 s)

| | VerveineJ assoc | NV before | NV + #85 | NV + #85, -Xmx4500m |
|---|---|---|---|---|
| Peak live | 2.98 GB | 5.28 GB | 3.60 GB | 3.40 GB |
| Peak RSS | 5.8 GB | 8.3 GB | 7.8 GB | 5.0 GB |
| Wall (sampling inflates) | 4:37 | 3:34 | 2:28 | 2:32 |
| JSON | 575 MB | 714 MB | 714 MB | |

Outputs of #85 and #86 are byte-identical to before on iDempiere.

## Known crashes on real projects (on main, no issue opened yet; user never answered)

1. NPE `TypeResolver.reference` from `ReferencedTypesVisitor` ~l.281: variable binding with null type (Kafka, Fineract).
2. `IllegalStateException: two variables with the same key` in `MemberResolver.register` ~l.352.
3. `ClassCastException` Class -> AnnotationType at `AnnotationVisitor` ~l.124 (Fineract).

Measurement builds work around 1 and 2 (`if (variable.getType() == null) return;`, throw -> `return;`).

## How to measure

- Peak RSS: `/usr/bin/time -v`. Live heap: `jcmd <pid> GC.class_histogram` every 5 s (forces a full GC);
  find the pid with `jcmd -l | awk '/newervaine.Main/'`.
- Retention paths: `-XX:FlightRecorderOptions:old-object-queue-size=2048 -XX:StartFlightRecording:settings=profile`,
  `jcmd <pid> JFR.dump path-to-gc-roots=true`, `jfr print --json --events jdk.OldObjectSample`.
- VerveineJ: `java -jar .../verveinej/app/build/libs/VerveineJ-Snapshot.jar -format json -anchor assoc -o out.json <dir>`.
- Newervaine heap cap: `JAVA_OPTS=-Xmx4500m` on the installed launcher.
- Push without changing git config: `git -c credential.helper= -c credential.helper='!gh auth git-credential' push`.

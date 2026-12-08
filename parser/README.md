# Newervaine parser

Java to FamixJava parser (#19), written from the documentation in `../docs`. Current slice (#48): the pipeline
(command line, JDT front end, Fame model, JSON/MSE writers) and the Packages only; every other entity comes later.

## Build and run

Needs a JDK 25 (Gradle toolchain) and, offline, the dependencies cached in `~/.m2` / `~/.gradle`.

```
cd parser
./gradlew --offline build
./gradlew --offline run --args="--source src/test/resources/examples/01-basic-class --output /tmp/x.json"
./gradlew --offline run --args="--source src/test/resources/examples/01-basic-class --format mse --output /tmp/x.mse"
```

Options: `--source <dir>` (repeatable), `--classpath <path>` (path-separated jars and directories),
`--java <level>` (default 21), `--format json|mse` (default json), `--output <file>`.

Usage errors (unknown option or Java level, missing source directory, unknown format) print a message on stderr
and exit with status 2. JDT errors in the analysed sources are reported on stderr and do not stop the run.

## Output notes

- The output is deterministic: Fame keeps its elements in a HashSet (identity-hash order, so ids changed between
  runs); `model/OrderedRepository` keeps insertion order instead.
- Fame does not export a boolean that is false: `isStub=false` is absent from the JSON/MSE. Moose reads an absent
  boolean as false.
- Fame's exporters close the stream they are given; `ModelWriter.write` closes it.

## Layout

- `src/main/java/newervaine/Main.java`, `Options.java`: command line.
- `frontend/`: `SourceParser`, JDT batch parse with bindings; JDT errors go to stderr, parsing continues.
- `model/`: `FamixModel` (Fame repository with the FamixJava metamodel, one `SourceLanguage`, package lookup),
  `ModelBuilder` (compilation unit to entities; Packages only for now).
- `output/`: `ModelWriter` interface, `JsonWriter`, `MseWriter` (Fame exporters). Add a format by implementing
  `ModelWriter` and registering it in `ModelWriter.forFormat`.
- `src/test/resources/examples/0N-*`: Java sources of the worked examples in `../docs/examples`.
  Tests check the analysed Packages of each; the library stub packages (`java`, `lang`, ...) are for a later slice.
- `libs/`: jars of FameJava and of the FamixJava model classes.

## The jars in `libs/`

Built from upstream sources by `libs/build-libs.sh [FameJava checkout] [VerveineJ checkout]` (plain `javac`,
Java 21 bytecode; only VerveineJ's generated model folder is taken, never its extractor). The commit ids are in
the jar names. Rerun it when the model classes are regenerated upstream, and update the names in `build.gradle.kts`.

## Gradle

Wrapper 9.6.1 (the first versions to run on Java 25). Dependencies: `org.eclipse.jdt.core` 3.48.0 (`mavenLocal()`
before `mavenCentral()`), the `libs/` jars (not the `-sources` one), JUnit 5 and Jackson (tests only, to check the JSON).

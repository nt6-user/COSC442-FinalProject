# Task 4 - Introduce Architecture Testing

## Tool and purpose

ArchUnit was added as a test-only dependency to express architecture constraints as
automated tests. It was chosen to protect the separation between the game's rules and
its JavaFX user interface, which the project README documents.

## Architecture rule

`ArchitectureTest` checks that the `engine`, `world`, `gen`, `entity`, `combat`, `effect`,
`item`, `quest`, `progression`, `persist`, and `util` packages do not depend on JavaFX.
The test excludes test classes from the analysis.

## Verification

- `.\mvnw.cmd -B test` passed after the architecture test was added (15 tests, 0 failures).
- `.\mvnw.cmd -B test -Dtest=ArchitectureTest` passed (1 ArchUnit test).
- `.\mvnw.cmd -B clean verify` passed after the architecture test was added; both JaCoCo
  coverage gates were met.

## Scope and remaining work

This rule guards the documented UI/core boundary; it is not a substitute for behavioral
regression tests. In particular, it does not meet the acceptance criteria of
[Issue #6](https://github.com/nt6-user/COSC442-FinalProject/issues/6), which remains open
for tests of high-risk gameplay behavior and before-and-after JaCoCo/PIT evidence.

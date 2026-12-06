# Task 4 - Introduce Architecture Testing

## Tool and purpose

ArchUnit was added as a test-only dependency to express architecture constraints as
automated tests. It was chosen to protect the separation between the game's rules and
its JavaFX user interface, which the project README documents.

jqwik was considered but not adopted after reviewing its maintainers' notice discouraging
use by AI coding agents.

## Architecture rule

`ArchitectureTest` checks that the `engine`, `world`, `gen`, `entity`, `combat`, `effect`,
`item`, `quest`, `progression`, `persist`, and `util` packages do not depend on JavaFX.
The test excludes test classes from the analysis.

## Verification

- `.\mvnw.cmd -B test` passed before the architecture test was added (14 existing tests).
- `.\mvnw.cmd -B test -Dtest=ArchitectureTest` passed (1 ArchUnit test).
- The full test suite and `.\mvnw.cmd -B clean verify` have not yet been run after adding
  the architecture test.

## Scope and remaining work

This rule guards the documented UI/core boundary; it is not a substitute for behavioral
regression tests. In particular, it does not meet the acceptance criteria of
[Issue #6](https://github.com/nt6-user/COSC442-FinalProject/issues/6), which remains open
for tests of high-risk gameplay behavior and before-and-after JaCoCo/PIT evidence.

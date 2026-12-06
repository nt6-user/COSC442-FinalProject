# Agent Instructions

## Purpose

Use these instructions for all AI-assisted work in this repository. The human contributor
remains responsible for reviewing, testing, and accepting every change.

## Before changing code

1. Read `README.md`, `BUGS.md`, `FEATURES.md`, `Task1.md`, and the relevant issue.
2. Identify the smallest implementation change that satisfies the requirement.
3. Check existing tests and add a failing focused test before fixing a defect when practical.
4. Preserve seeded generation and replay behavior unless the issue explicitly changes rules.
5. Do not commit secrets, local settings, generated output, or gameplay save files.

## Engineering requirements

- Java 17; keep public behavior and existing APIs compatible unless the issue requires a change.
- Follow the existing package structure and JUnit 5/JaCoCo/PIT/SpotBugs setup.
- Make state changes explicit and avoid mutating game or persistence state before operation success.
- Keep UI code separate from core game rules.
- Add or update tests for bugs, features, boundary cases, and regression-sensitive behavior.
- Prefer deterministic tests and seeded randomness.
- Add no unrelated refactoring unless it is required for testability or a directly related defect.

## Verification

Run the smallest relevant test first, then the complete quality build:

```powershell
.\mvnw.cmd -B test
.\mvnw.cmd -B clean verify
```

When testing a specific class:

```powershell
.\mvnw.cmd -B test -Dtest=ClassName
```

For mutation work:

```powershell
.\mvnw.cmd -B org.pitest:pitest-maven:mutationCoverage
```

For static-analysis triage:

```powershell
.\mvnw.cmd -B compile spotbugs:spotbugs
```

Do not report a change as complete until:

- Relevant tests pass
- `clean verify` passes
- Coverage reports are generated
- The diff is reviewed
- The related GitHub Issue is updated with reproduction and verification evidence

## Issues and commits

- Link meaningful commits and pull requests to the relevant issue.
- Describe defect evidence, root cause, fix, and verification in issue comments.
- Close issues only after the change and regression evidence are verified.
- Commit only source, tests, configuration, documentation, and required artifacts.

# Task 2 - Quality Engineering Workflow

## Purpose

This task establishes the repository infrastructure used to organize, verify, and document
software quality work.

## GitHub issue workflow

The repository includes issue templates for:

- Beta or discovered defects
- Software quality improvements
- Product features

Recommended labels:

- `bug` - reported or discovered defects
- `enhancement` - product features
- `quality` - testing, CI, maintainability, or static-analysis work
- `needs-reproduction` - evidence has not confirmed the report
- `verified` - the fix or improvement has passed verification

Issue records should include a reproducible problem statement or proposed improvement,
supporting evidence, risk and priority, acceptance criteria, and verification results.
Commits and pull requests should reference related Issues. Keep an Issue open until the
associated change has been tested and verified.

The pull request template asks contributors to link the Issue, report test and quality
evidence, and consider save/replay impact.

## AI agent workflow

`AGENTS.md` provides persistent repository instructions for AI-assisted work. It requires
agents to:

- Read relevant project documentation and issue context
- Preserve game, save, and replay behavior
- Add or update focused tests
- Verify changes with Maven
- Review generated diffs and update issue evidence

The human contributor remains responsible for final review and acceptance.

## Continuous integration

`.github/workflows/quality.yml` runs on pushes, pull requests, and manual dispatch. The
workflow:

1. Uses Java 17 and Maven
2. Runs a clean test and verification build
3. Enforces baseline line coverage of at least 30%
4. Enforces baseline branch coverage of at least 20%
5. Uploads JUnit and JaCoCo reports as workflow artifacts
6. Generates and uploads a SpotBugs report for triage

The coverage thresholds preserve the initial baseline and provide a quality floor as the
project evolves. They should be raised only as coverage increases through meaningful tests,
not low-value tests added to satisfy a metric.

## Local validation

```powershell
.\mvnw.cmd -B clean verify
.\mvnw.cmd -B compile spotbugs:spotbugs
.\mvnw.cmd -B org.pitest:pitest-maven:mutationCoverage
```

# Task 8 - Reassess Final Software Quality

## Assessment scope

The final assessment repeats the Task 1 test, JaCoCo, PIT, and SpotBugs checks and
reviews the current CI workflow and issue state. Results below were collected on
2026-12-06. The Task 1 values are the inherited baseline recorded in `Task1.md`.

## Before-and-after evidence

| Measure | Inherited baseline | Final assessment | Change |
|---|---:|---:|---:|
| JUnit tests | 14 | 35 | +21 |
| Test failures / errors / skipped | 0 / 0 / 0 | 0 / 0 / 0 | No regressions in the suite |
| JaCoCo line coverage | 30.48% | 40.94% | +10.46 percentage points |
| JaCoCo branch coverage | 20.60% | 32.54% | +11.94 percentage points |
| PIT mutations generated | 5,199 | 5,225 | +26 |
| PIT mutations killed | 442 (9%) | 754 (14%) | +312; +5 percentage points |
| PIT mutations with no coverage | 4,084 | 3,589 | -495 |
| PIT test strength | 40% | 46% | +6 percentage points |
| SpotBugs findings | 48 medium, 0 errors | 48 medium, 0 errors | No measured change |

Final JaCoCo coverage was 2,498 of 6,101 lines and 1,061 of 3,261 branches. Both
configured coverage gates (30% line and 20% branch) pass. PIT's final run emitted
worker timeout and memory-error warnings; its 14% score is useful comparative evidence,
but the incomplete mutants limit how strongly it can be interpreted. The generated
mutation count also changed as the codebase grew, so percentages are more informative
than raw killed-mutant counts.

## Verification and process improvements

- `.\mvnw.cmd -B clean test` passed: 35 tests, no failures, errors, or skips.
- `.\mvnw.cmd -B clean verify` passed and generated JaCoCo reports; both coverage gates
  passed.
- `.\mvnw.cmd -B org.pitest:pitest-maven:mutationCoverage` completed successfully,
  with the limitations noted above.
- `.\mvnw.cmd -B spotbugs:check` reported the same 48 medium findings as the baseline
  and exited unsuccessfully because of those findings; it reported zero errors.
- Compared with the inherited CI configuration, `.github/workflows/quality.yml` now
  runs `clean verify`, enforces JaCoCo thresholds, and uploads test, coverage, and
  SpotBugs reports.

The five beta-reported defects have focused code fixes and regression tests recorded in
`Task6.md`. The implemented Task 7 feature and Easter egg are recorded in `Task7.md` and
commit `5a118ed`.

## Remaining risks and recommended work

1. **Behavioral coverage remains limited.** Although line and branch coverage improved,
   3,589 mutations still had no coverage and overall coverage remains below half of
   executable lines. Expand tests for persistence, AI, progression, and command
   interactions rather than treating test count alone as quality.
2. **Replay evidence is not end-to-end for the new feature.** Throwable-potion tests
   check command encoding and random-stream stability, but do not save, continue, and
   replay a complete run containing potion throws. Add that integration regression.
3. **Mutation results need further triage.** PIT reported timeout and memory-error
   warnings, and 46% test strength leaves many surviving mutants. Improve focused
   assertions for high-risk rules and investigate resource settings before relying on
   small score changes.
4. **Static-analysis findings remain unresolved.** The 48 medium SpotBugs findings
   include mutable-state exposure and constructor-validation patterns. Triage them
   individually, address correctness risks, and document justified false positives
   rather than suppressing findings wholesale.
5. **Issue traceability is incomplete.** Issue #1 is closed, but Issues #2-#6 are open
   and have no comments as of this assessment, despite fixes or tests being recorded in
   the repository. No Task 7 feature or Easter-egg issue appears in the issue list.
   Add verification evidence to the relevant issues and create the missing Task 7 issue
   records before treating tracking as complete.
6. **No GUI end-to-end evidence was collected.** The automated suite primarily verifies
   game rules and does not establish that the JavaFX experience works across platforms.

## Overall conclusion

The final system is measurably better protected than the inherited version: more
regressions are covered, line and branch coverage are higher, mutation effectiveness
improved, quality gates run in CI, and all five reported beta defects have regression
coverage. It is not fully assured: coverage and mutation strength remain modest, static
analysis still fails its check goal, persistence behavior for potion throws lacks an
end-to-end test, and several GitHub issues lack resolution evidence.

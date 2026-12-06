# Initial Quality Baseline

This baseline is the pre-change assessment of the starter repository for The Halls of 7800.
The assessment combines build and test results, JaCoCo coverage, PIT mutation testing,
SpotBugs static analysis, source-size measurements, CI configuration review, and beta
reports in `BUGS.md`.

Commands run:

```powershell
.\mvnw.cmd -B clean test
.\mvnw.cmd -B org.pitest:pitest-maven:mutationCoverage
.\mvnw.cmd -B spotbugs:check
```

JaCoCo coverage was generated during the Maven test run. PIT and SpotBugs provide
additional mutation and static-analysis evidence.

## Measured baseline

| Measure | Initial value |
|---|---:|
| JUnit tests run | 14 |
| JUnit failures / errors / skipped | 0 / 0 / 0 |
| Statement/line coverage | 30.48% |
| Branch coverage | 20.60% |
| PIT mutations generated | 5,199 |
| PIT mutations killed | 442 (9%) |
| PIT mutations with no coverage | 4,084 |
| PIT test strength | 40% |
| SpotBugs findings | 48 medium, 0 errors |

The starter suite compiles and passes, but it has relatively little regression coverage for a 14,499-line Java application. Coverage is concentrated in lower-level world,
generation, inventory, effect, and persistence behavior; major UI, AI, persistence, quest, progression, and command areas remain largely untested.

PIT measured low mutation effectiveness: only 442 of 5,199 generated mutations were
killed. The 29% line coverage reported for mutated classes and 40% test strength indicate
that additional tests must improve assertions and edge-case coverage, not merely increase
the test count.

SpotBugs reported 48 medium findings and no high or low findings in this run. 

## Repository and CI baseline

- The project is Java 17 and uses Maven, JUnit 5, JaCoCo, PIT, SpotBugs, and JavaFX.
- The starter CI workflow runs `mvnw clean test` on pushes and pull requests.
- CI does not upload or check JaCoCo coverage, run mutation testing, run SpotBugs, or
  enforce quality gates.
- GitHub Issues and pull-request templates are not established.
- No persistent `AGENTS.md` instructions exist yet.
- The repository begins with one starter commit and a clean working tree.
- The existing build output and test reports are ignored through `target/`.

## Beta-user defect risk assessment

| Report | Likely risk | Priority rationale |
|---|---|---|
| Shield/poison interaction | High | A defensive item can fail to prevent associated on-hit effects, directly affecting player survival and trust in combat rules. |
| Lost gold/full-inventory purchase | High | Produces an unrecoverable economy loss and likely indicates incorrect transaction ordering or missing inventory rollback. |
| Archivist counts only one page | High / correctness | Quest state is not using collection count correctly, causing an objectively incorrect progression result. |
| Continue restores inconsistent state | High | Save/continue is core persistence behavior and can restore health, position, or monsters incorrectly. |
| Fallen past guardian | High / progression | Bypasses required guardian progression and allows an invalid route to later floors. |

## Highest-risk quality weaknesses

1. **Low behavioral coverage and mutation effectiveness:** 14 tests provide limited
   evidence for a large stateful game.

2. **Stateful save/replay and persistence risk:** save, continue, and replay span game
   state, randomness, traps, monsters, and player data.

3. **Transaction safety:** the shop report suggests possible mutation before success is
   confirmed, creating a rollback or atomicity risk.

4. **Cross-system rule consistency:** effects, combat, inventory, quests, and command
   execution interact through several command and event paths.

5. **Maintainability and encapsulation:** static analysis identifies widespread exposure
   of mutable internal state, especially in `GameSession`, `Player`, item, world, and UI
   classes.
   
6. **CI evidence is incomplete:** the workflow proves compilation and unit-test execution
   only; it neither publishes evidence nor checks quality thresholds.

## Initial improvement priorities

1. Preserve and diagnose the five beta reports with issue-based investigation and
   regression tests. Prioritize economy atomicity, shield/effect interaction, quest counting,
   save/continue fidelity, and guardian progression in that order, after reproducing them.
2. Add focused command, persistence, effect, shop, inventory, and quest tests that improve
   branches and mutation effectiveness around high-risk behavior.
3. Improve CI to publish test and JaCoCo evidence, run static analysis, and add explicit
   quality gates without treating every framework warning as a defect.
4. Introduce an `AGENTS.md` and a simple issue/verification workflow so agent-generated
   work remains reviewable and reproducible.
5. Triage SpotBugs findings and fix actionable correctness or maintainability issues,
   while documenting or suppressing justified framework-sensitive warnings.
6. Implement one product feature and one Easter egg only after the change boundaries and
   replay/save impact are understood.

## Baseline limitations

This baseline does not provide GUI end-to-end evidence, mutation coverage for every
package, or a confirmed reproduction of the beta reports. The JaCoCo and PIT numbers
must therefore be interpreted as code-level evidence, not proof of gameplay correctness.
SpotBugs constructor warnings can be caused by conservative validation patterns and need
human triage. Final reassessment should use the same commands and comparable metrics.

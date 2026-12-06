# Task 3 - Prioritize Quality Improvements

## Assessment basis

Priorities were based on the initial quality baseline in [Task1.md](./Task1.md), the
unconfirmed beta reports in [BUGS.md](./BUGS.md), and source-code inspection. The baseline
showed 14 passing tests, 30.48% statement/line coverage, 20.60% branch coverage, a 9% PIT
mutation score, and 48 medium SpotBugs findings.


## Prioritized GitHub Issues

| Priority | Issue | Risk and rationale |
|---|---|---|
| P1 | [#1 - Prevent purchases from charging players when inventory is full](https://github.com/nt6-user/COSC442-FinalProject/issues/1) | The shop can charge the player and remove stock before inventory insertion fails, causing loss of both gold and the item. |
| P1 | [#2 - Preserve stunned turns in save and replay state](https://github.com/nt6-user/COSC442-FinalProject/issues/2) | A stunned turn is consumed without recording an action, which can make replay-based Continue diverge from the saved game state. |
| P1 | [#3 - Prevent trapdoors from bypassing living guardians](https://github.com/nt6-user/COSC442-FinalProject/issues/3) | Trapdoor generation and triggering do not consistently enforce the living-boss restriction used by staircase descent. |
| P1 | [#4 - Do not apply poison when a shield absorbs all damage](https://github.com/nt6-user/COSC442-FinalProject/issues/4) | Combat checks the pre-shield damage amount when deciding whether to apply an on-hit effect, so a fully absorbed hit may still poison the player. |
| P2 | [#5 - Count stacked requirements pages toward the Archivist quest](https://github.com/nt6-user/COSC442-FinalProject/issues/5) | Quest progress counts matching item stacks rather than their quantities, so a stack of three pages may count as one. |
| Quality improvement | [#6 - Improve regression tests for high-risk gameplay rules](https://github.com/nt6-user/COSC442-FinalProject/issues/6) | Low baseline coverage and mutation effectiveness provide limited confidence in core gameplay boundaries; focused deterministic tests are needed. |

The P1 issues can cause lost resources, inconsistent saved state, unintended progression,
or avoidable damage. The requirements-page issue is P2 because it blocks an optional quest
and reward. The test-quality Issue addresses broader regression protection for these
high-risk behaviors.



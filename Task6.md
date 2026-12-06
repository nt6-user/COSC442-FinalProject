# Task 6 - Resolve Reported and Discovered Defects

## Summary

All five beta-reported defects in `BUGS.md` now have code fixes and focused regression
coverage. The fixes prioritize lost purchases, save/replay fidelity, guardian progression,
combat status effects, and quest completion.

## Defects addressed

| GitHub issue | Defect and resolution | Verification |
|---|---|---|
| [#1](https://github.com/nt6-user/COSC442-FinalProject/issues/1) | A full inventory could consume gold and shop stock without delivering the item. `Shop.buy` now checks capacity before mutating the purchase state. | `ShopTest` reproduces the rejected full-pack armor purchase and verifies gold and stock remain unchanged. Before the fix, the test showed gold falling from 35 to 5. |
| [#2](https://github.com/nt6-user/COSC442-FinalProject/issues/2) | Stunned turns were omitted from the run recording. `GameSession.submit` now records an accepted command before processing the stun branch. | `GameSessionTest.stunnedActionIsRecordedForReplay` applies stun, submits a wait, and verifies the command appears in the recording. The exact seed-61 snare sequence was not reproduced; the test isolates the missing-recording cause. |
| [#3](https://github.com/nt6-user/COSC442-FinalProject/issues/3) | A trapdoor could bypass a living guardian. `Traps.trigger` now blocks descent while a guardian lives, and `TrapPlacer` excludes trapdoors on guardian floors while preserving the existing exclusions above guardians and near the dungeon's end. | `TrapsTest` uses seed 4 at depth 3 and verifies the player remains on the guardian floor. `TrapPlacerTest` verifies trapdoor weights are zero on guardian floors and the floor above. |
| [#4](https://github.com/nt6-user/COSC442-FinalProject/issues/4) | A poison effect could apply when a shield absorbed all attack damage. `CombatResolver` now applies on-hit effects only when damage gets through the shield. | `CombatResolverTest.fullyAbsorbedHitDoesNotInflictPoison` verifies that all 3 damage is absorbed and the player is not poisoned. |
| [#5](https://github.com/nt6-user/COSC442-FinalProject/issues/5) | The Archivist counted stacks rather than individual requirements pages. `QuestLog.countQuestItems` now sums the quantity in matching stacks. | `QuestLogTest.countsEveryRequirementsPageInAStack` verifies three pages in one inventory stack count as three. |

## Verification

On 2026-12-06, `.\mvnw.cmd -B clean verify` passed with 25 tests, zero failures,
errors, or skips. The configured JaCoCo coverage checks were met. Focused regression
tests also passed for the combat and quest fixes.

## Repository history

Production fixes are recorded in these commits:

- Shop transaction: `72621e9`
- Stunned command recording: `e7f324f`
- Guardian trapdoor runtime guard: `8a4ae8f`
- Guardian-floor trapdoor generation guard: `09955bc`
- Shield and poison interaction: `629389f`
- Requirements-page stack counting: `4bee029`

## GitHub issue follow-up

Issue #1 is closed. As checked on 2026-12-06, Issues #2-#5 remain open and have no
resolution comments. 

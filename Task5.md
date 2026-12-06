# Task 5 - Improve Overall Software Quality

## Quality work

Task 1 showed limited regression protection: 14 tests, 30.48% line coverage, 20.60%
branch coverage, and a 9% PIT mutation score. This task adds deterministic behavior checks
and strengthens the purchase transaction beyond the architecture rule introduced in Task 4.

- `DungeonGeneratorTest` checks generated floors at depths 1-9 with four fixed seeds. Each
  floor must pass `FloorValidator`, and repeated generation must render identically.
- `ShopTest` covers a successful purchase, insufficient funds, invalid stock indexes, and
  a full-pack armor purchase. It checks inventory, gold, and stock state.
- `Shop.buy` now checks inventory capacity before charging or removing stock. The item is
  identified only after it has been added successfully; an unexpected add failure refunds
  the purchase price.

The full-pack regression test reproduced the reported loss before the fix: the player had
35 gold before purchase but only 5 afterward, despite the full pack rejecting the armor.
The test passes after the transaction change.

## Verification and before/after evidence

| Measure | Task 1 baseline | After Task 5 changes |
|---|---:|---:|
| JUnit tests | 14 | 20 |
| JaCoCo line coverage | 30.48% | 33.69% |
| JaCoCo branch coverage | 20.60% | 23.64% |
| PIT mutations generated | 5,199 | 5,204 |
| PIT mutations killed | 442 (9%) | 559 (11%) |
| PIT mutations with no coverage | 4,084 | 3,950 |
| PIT test strength | 40% | 45% |

`.\mvnw.cmd -B clean verify` passed with 20 tests and both configured JaCoCo gates met.
PIT completed successfully. It emitted worker-timeout warnings and reported timed-out
mutants, so the mutation result should be treated as evidence with that limitation.

## Related issues and remaining risk

- [Issue #1](https://github.com/nt6-user/COSC442-FinalProject/issues/1): the full-pack
  transaction report is reproduced by the regression test and the fix is verified. Add
  this evidence to the issue before closing it.
- [Issue #6](https://github.com/nt6-user/COSC442-FinalProject/issues/6): this work improves
  test coverage, but other proposed high-risk paths still need regression tests. Keep the
  issue open and add the before/after JaCoCo/PIT results there.

Overall coverage and mutation effectiveness improved, but many mutations still have no
coverage. The remaining high-risk gameplay paths and surviving mutants need further
investigation.

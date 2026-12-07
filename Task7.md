# Task 7 - Product Feature and Easter Egg

## Feature selected

Implemented Option A from `FEATURES.md`: throwable potions. Potions use the existing
Throw command, target selection, range, trajectory, and `T:<slot>` recording token.
Harmful potions apply their existing status rules to the struck monster; beneficial
potions are wasted. A short throw shatters without affecting a creature or leaving an
item behind. Liquid fire also ignites tall grass at the shatter location. Successful
effects identify the potion kind, while wasted or resisted potions remain unidentified.
Potion throws do not consume combat randomness, and existing thrown missiles retain
their damage and floor-placement behavior.

## Easter egg

Starting a run with the player name `Bug Hunter` displays a brass beetle's greeting:
"A brass beetle salutes you: \"Happy hunting!\"" The name check is case-insensitive.
This only adds a message; it does not change turns, game state, or seeded randomness.

## Verification

- `ThrowCommandTest` covers harmful and beneficial potions, resistance, wet targets,
  liquid-fire grass ignition on hit and short throw, shattering, target alerts, rejection
  when no target is available, replay-token compatibility, unchanged combat randomness,
  and thrown-dart behavior.
- `GameSessionTest.bugHunterNameTriggersTheHiddenGreeting` verifies the Easter egg and
  confirms that it does not advance a turn.
- `.\mvnw.cmd -B clean verify` passed on 2026-12-06: 35 tests, zero failures, errors,
  or skips; JaCoCo coverage checks passed.

## GitHub issue follow-up

No Task 7 issue was found, and the GitHub tools available in this session support
reading issues but not creating or commenting on them. Create issue records for the
throwable-potion feature and the Easter egg, then add the resulting issue references and
commit IDs here to complete external traceability.

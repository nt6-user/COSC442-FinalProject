package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    private record PotionEffect(Potion.Kind potion, EffectType effect, int duration, int magnitude) {
    }

    @Test
    void thrownHarmfulPotionsApplyTheirEffectsAndIdentifyWhenTheyTakeHold() {
        List<PotionEffect> effects = List.of(
                new PotionEffect(Potion.Kind.POISON, EffectType.POISONED, 6, 2),
                new PotionEffect(Potion.Kind.CONFUSION, EffectType.CONFUSED, 8, 0),
                new PotionEffect(Potion.Kind.BLINDNESS, EffectType.BLINDED, 10, 0),
                new PotionEffect(Potion.Kind.LIQUID_FIRE, EffectType.BURNING, 4, 2));

        for (PotionEffect expected : effects) {
            GameSession game = gameWithRow("#@......#");
            Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
            Potion potion = addPotion(game, expected.potion(), 2);

            CommandResult result = throwPotion(game, potion);

            assertTrue(result.performed(), expected.potion().toString());
            assertEquals(game.player().actionCost(), result.timeCost());
            assertEquals(1, potion.quantity());
            assertTrue(target.effects().has(expected.effect()), expected.potion().toString());
            assertEquals(expected.duration(), target.effects().remaining(expected.effect()));
            assertEquals(expected.magnitude(), target.effects().magnitude(expected.effect()));
            assertTrue(game.identification().isKnown(expected.potion()));
            assertEquals(Monster.State.HUNTING, target.state());
            assertEquals(game.player().position(), target.lastKnownPlayerPosition());
            assertTrue(game.contents().itemsAt(target.position()).isEmpty());
        }
    }

    @Test
    void thrownBeneficialPotionIsWastedWithoutIdentifyingIt() {
        GameSession game = gameWithRow("#@......#");
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        target.takeDamage(5);
        int hpBefore = target.hp();
        Potion potion = addPotion(game, Potion.Kind.VITALITY, 1);

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed());
        assertEquals(hpBefore, target.hp());
        assertFalse(game.identification().isKnown(Potion.Kind.VITALITY));
        assertEquals(Monster.State.HUNTING, target.state());
        assertTrue(game.messages().lastText().contains("wasted"));
        assertTrue(game.contents().itemsAt(target.position()).isEmpty());
    }

    @Test
    void poisonResistedByMonsterDoesNotIdentifyPotion() {
        GameSession game = gameWithRow("#@......#");
        Monster target = addTarget(game, MonsterType.MEMORY_LEAK_OOZE, new Position(4, 1));
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed());
        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.HUNTING, target.state());
        assertTrue(game.messages().lastText().contains("wasted"));
    }

    @Test
    void liquidFireIgnitesGrassButDoesNotIdentifyWhenTargetCannotBurn() {
        for (MonsterType type : List.of(MonsterType.OFF_BY_ONE_GOBLIN, MonsterType.ZERO_DAY_WYRM)) {
            GameSession game = gameWithRow("#@..\"...#");
            Monster target = addTarget(game, type, new Position(4, 1));
            if (type == MonsterType.OFF_BY_ONE_GOBLIN) {
                target.applyEffect(EffectType.WET, 5, 0);
            }
            Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);

            CommandResult result = throwPotion(game, potion);

            assertTrue(result.performed());
            assertTrue(game.contents().fireAt(target.position()) > 0);
            assertFalse(target.effects().has(EffectType.BURNING));
            assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        }
    }

    @Test
    void potionThatFallsShortShattersWithoutAffectingTargetOrLandingOnFloor() {
        GameSession game = gameWithRow("#@.:....#");
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(5, 1));
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed());
        assertFalse(game.player().inventory().contains(potion));
        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.SLEEPING, target.state());
        assertTrue(game.contents().itemsAt(new Position(2, 1)).isEmpty());
        assertTrue(game.messages().lastText().contains("falls short"));
        assertTrue(game.messages().lastText().contains("shatters"));
    }

    @Test
    void liquidFireIgnitesGrassWhereAShortThrowShatters() {
        GameSession game = gameWithRow("#@:.....#");
        Position grass = game.player().position();
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(5, 1));
        Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed());
        assertTrue(game.contents().fireAt(grass) > 0);
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertEquals(Monster.State.SLEEPING, target.state());
    }

    @Test
    void throwingWithoutATargetInRangeDoesNotConsumePotion() {
        GameSession game = gameWithRow("#@......#");
        Potion potion = addPotion(game, Potion.Kind.CONFUSION, 1);

        CommandResult result = throwPotion(game, potion);

        assertFalse(result.performed());
        assertEquals(0, result.timeCost());
        assertTrue(game.player().inventory().contains(potion));
        assertFalse(game.identification().isKnown(Potion.Kind.CONFUSION));
    }

    @Test
    void potionThrowUsesExistingReplayTokenAndDoesNotConsumeCombatRandomness() {
        assertEquals(new ThrowCommand(3), CommandCodec.decode(new ThrowCommand(3).encode()));

        GameSession game = gameWithRow("#@......#");
        GameSession reference = gameWithRow("#@......#");
        addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        addTarget(reference, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);
        addPotion(reference, Potion.Kind.POISON, 1);
        long expectedNextCombatValue = reference.rng(RandomStream.COMBAT).nextLong();

        throwPotion(game, potion);

        assertEquals(expectedNextCombatValue, game.rng(RandomStream.COMBAT).nextLong());
    }

    @Test
    void throwingDartsStillDamagesTargetsAndLeavesMissilesOnTheFloor() {
        GameSession game = gameWithRow("#@......#");
        Monster target = addTarget(game, MonsterType.OFF_BY_ONE_GOBLIN, new Position(4, 1));
        ThrownWeapon dart = new ThrownWeapon(ThrownWeapon.Kind.DART, 1);
        assertTrue(game.player().inventory().add(dart));
        int hpBefore = target.hp();
        int slot = game.player().inventory().indexOf(dart);

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertTrue(target.hp() < hpBefore);
        assertFalse(game.player().inventory().contains(dart));
        assertTrue(game.contents().itemsAt(target.position()).stream()
                .anyMatch(item -> item instanceof ThrownWeapon));
    }

    private static GameSession gameWithRow(String row) {
        return new GameSession(42L,
                new FixedFloorSource().add("Test floor", "#########", row, "#########"),
                "Tester");
    }

    private static Monster addTarget(GameSession game, MonsterType type, Position position) {
        Monster target = new Monster(type, position, true);
        game.addMonster(target);
        return target;
    }

    private static Potion addPotion(GameSession game, Potion.Kind kind, int quantity) {
        Potion added = new Potion(kind, quantity);
        assertTrue(game.player().inventory().add(added));
        return game.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == kind)
                .findFirst()
                .orElseThrow();
    }

    private static CommandResult throwPotion(GameSession game, Potion potion) {
        return new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);
    }
}

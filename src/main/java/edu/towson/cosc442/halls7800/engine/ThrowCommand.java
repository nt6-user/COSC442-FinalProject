package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile or potion from a pack slot at the nearest visible monster within range.
 * Missiles land under the target (or where their flight stopped) and can be picked up again.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    private record PotionEffect(EffectType type, int duration, int magnitude) {
    }

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon) && !(item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        Item one = player.inventory().removeOne(item);
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (one instanceof Potion potion) {
            throwPotion(session, player, target, potion, landing);
        } else {
            ThrownWeapon missile = (ThrownWeapon) one;
            if (landing.equals(target.position())) {
                Combat.attackWith(session, player, target, missile.profile(player.accuracy()), true);
                session.placeItem(target.position(), missile);
            } else {
                session.placeItem(landing, missile);
                session.message("The " + missile.name(session.identification()) + " falls short.");
            }
        }
        return CommandResult.acted(player.actionCost());
    }

    private static void throwPotion(GameSession session, Player player, Monster target, Potion potion,
                                    Position landing) {
        String name = potion.name(session.identification());
        if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, landing);
        }
        if (!landing.equals(target.position())) {
            session.message("The " + name + " falls short and shatters. It is wasted.");
            return;
        }

        target.alert();
        target.setLastKnownPlayerPosition(player.position());
        PotionEffect effect = effectFor(potion.kind());
        if (effect == null) {
            session.message("The " + name + " shatters on " + target.object() + ", but it is wasted.");
            return;
        }
        EffectManager.Outcome outcome = target.applyEffect(effect.type(), effect.duration(), effect.magnitude());
        if (outcome != EffectManager.Outcome.APPLIED && outcome != EffectManager.Outcome.STACKED) {
            session.message("The " + name + " shatters on " + target.object()
                    + ", but has no effect; it is wasted.");
            return;
        }

        boolean newlyKnown = session.identification().learn(potion.kind());
        String identification = newlyKnown
                ? "It was a potion of " + potion.kind().displayName() + "! " : "";
        session.message(identification + "The " + name + " shatters on " + target.object() + ". "
                + target.subject() + " is " + effect.type().adjective() + ".");
    }

    private static PotionEffect effectFor(Potion.Kind kind) {
        return switch (kind) {
            case POISON -> new PotionEffect(EffectType.POISONED, 6, 2);
            case CONFUSION -> new PotionEffect(EffectType.CONFUSED, 8, 0);
            case BLINDNESS -> new PotionEffect(EffectType.BLINDED, 10, 0);
            case LIQUID_FIRE -> new PotionEffect(EffectType.BURNING, 4, 2);
            default -> null;
        };
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}

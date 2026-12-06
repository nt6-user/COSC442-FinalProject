package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapsTest {

    @Test
    void trapdoorCannotDescendWhileGuardianLives() {
        GameSession game = GameFactory.newGame(4L, "Tester", Difficulty.UNDERGRADUATE);
        game.changeFloor(3);

        assertNotNull(game.livingBoss());

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(3, game.depth());
        assertNotNull(game.livingBoss());
    }
}

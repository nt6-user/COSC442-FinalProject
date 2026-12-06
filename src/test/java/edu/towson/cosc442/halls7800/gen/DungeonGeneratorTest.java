package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.world.Floor;
import java.util.List;
import org.junit.jupiter.api.Test;

class DungeonGeneratorTest {

    @Test
    void sameSeedProducesSameFloor() {
        Floor first = new DungeonGenerator().generate(3, 12345L, true);
        Floor second = new DungeonGenerator().generate(3, 12345L, true);

        assertEquals(AsciiRenderer.render(first, null, false), AsciiRenderer.render(second, null, false));
    }

    @Test
    void generatedFloorsAreValidAndDeterministicAcrossDepthsAndSeeds() {
        long[] seeds = {0L, 1L, Long.MIN_VALUE, Long.MAX_VALUE};
        FloorValidator validator = new FloorValidator();

        for (int depth = 1; depth <= 9; depth++) {
            for (long seed : seeds) {
                Floor first = new DungeonGenerator().generate(depth, seed, true);
                Floor second = new DungeonGenerator().generate(depth, seed, true);
                String context = "depth " + depth + ", seed " + seed;
                List<String> problems = validator.validate(first, true);

                assertTrue(problems.isEmpty(), "Invalid generated floor at " + context + ": " + problems);
                assertEquals(AsciiRenderer.render(first, null, false),
                        AsciiRenderer.render(second, null, false),
                        "Generated floor changed for " + context);
            }
        }
    }
}

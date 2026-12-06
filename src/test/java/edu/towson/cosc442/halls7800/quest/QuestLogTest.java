package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countsEveryRequirementsPageInAStack() {
        Inventory pack = new Inventory();
        for (int i = 0; i < 3; i++) {
            assertTrue(pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        }

        assertEquals(1, pack.ofType(QuestItem.class).size());
        assertEquals(3, QuestLog.countQuestItems(pack, QuestItem.Kind.REQUIREMENTS_PAGE));
    }
}

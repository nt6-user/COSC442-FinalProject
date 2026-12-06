package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void successfulPurchaseTransfersStockAndChargesExactPrice() {
        Shop shop = newShop();
        Player player = newPlayer();
        Identification identification = new Identification(new SplitMixRng(67890L));
        Item item = shop.stock().get(0);
        int price = Shop.buyPrice(item);
        player.addGold(price + 5);

        String message = shop.buy(0, player, identification);

        assertTrue(message.startsWith("You buy"));
        assertEquals(5, player.gold());
        assertTrue(player.inventory().contains(item));
        assertFalse(shop.stock().contains(item));
    }

    @Test
    void insufficientGoldLeavesStockAndPlayerUnchanged() {
        Shop shop = newShop();
        Player player = newPlayer();
        Identification identification = new Identification(new SplitMixRng(67890L));
        Item item = shop.stock().get(0);
        int price = Shop.buyPrice(item);
        player.addGold(price - 1);

        String message = shop.buy(0, player, identification);

        assertTrue(message.contains("Come back"));
        assertEquals(price - 1, player.gold());
        assertTrue(player.inventory().items().isEmpty());
        assertTrue(shop.stock().contains(item));
    }

    @Test
    void invalidStockIndexesLeaveStockAndPlayerUnchanged() {
        Shop shop = newShop();
        Player player = newPlayer();
        Identification identification = new Identification(new SplitMixRng(67890L));
        Item item = shop.stock().get(0);

        for (int index : new int[] {-1, shop.stock().size()}) {
            String message = shop.buy(index, player, identification);
            assertTrue(message.contains("Don't have one"));
        }

        assertEquals(0, player.gold());
        assertTrue(player.inventory().items().isEmpty());
        assertTrue(shop.stock().contains(item));
    }

    @Test
    void fullPackRejectsArmorPurchaseWithoutConsumingGoldOrStock() {
        Shop shop = newShop();
        Player player = newPlayer();
        Identification identification = new Identification(new SplitMixRng(67890L));
        for (int slot = 0; slot < player.inventory().capacity(); slot++) {
            assertTrue(player.inventory().add(new Armor(Armor.Kind.LEATHER, 0, true)));
        }

        int armorIndex = -1;
        Armor armor = null;
        for (int index = 0; index < shop.stock().size(); index++) {
            if (shop.stock().get(index) instanceof Armor stockedArmor) {
                armorIndex = index;
                armor = stockedArmor;
                break;
            }
        }
        assertNotNull(armor, "shop should stock armor");

        int goldBefore = Shop.buyPrice(armor) + 5;
        player.addGold(goldBefore);
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());

        String message = shop.buy(armorIndex, player, identification);

        assertTrue(message.contains("pack's full"));
        assertEquals(goldBefore, player.gold());
        assertEquals(inventoryBefore, player.inventory().items());
        assertTrue(shop.stock().contains(armor));
    }

    private static Shop newShop() {
        return new Shop(new ItemGenerator(), new SplitMixRng(12345L));
    }

    private static Player newPlayer() {
        return new Player("Tester", new Position(1, 1));
    }
}

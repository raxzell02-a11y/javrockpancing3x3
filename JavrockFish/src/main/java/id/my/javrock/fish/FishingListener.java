package id.my.javrock.fish;

import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class FishingListener implements Listener {

    private final ConfigManager configManager;
    private final ItemFactory itemFactory;

    public FishingListener(ConfigManager configManager, ItemFactory itemFactory) {
        this.configManager = configManager;
        this.itemFactory = itemFactory;
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        if (!(event.getCaught() instanceof Item caughtItem)) return;

        Player player = event.getPlayer();
        ItemStack rodItem = player.getInventory().getItemInMainHand();
        int rodTier = itemFactory.getRodTier(rodItem);

        double multiplier = 1.0;
        FishModels.RodTier tierObj = configManager.getRods().get(rodTier);
        if (tierObj != null) {
            multiplier += tierObj.getRareBonus();
        }

        // Cek apakah pemain membawa umpan spesial di inventory
        boolean hasBait = consumeOneBait(player);
        if (hasBait) {
            multiplier += 0.75;
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // Peluang drop Mutiara Arus (Upgrade Crystal)
        if (rng.nextDouble(100.0) < configManager.getCrystalDropChance() * Math.min(multiplier, 2.5)) {
            player.getInventory().addItem(itemFactory.createUpgradeCrystal(1));
            player.sendMessage(TextUtil.parse("<aqua>✦ Kamu menemukan <gradient:#38ef7d:#11998e><bold>ᴍᴜᴛɪᴀʀᴀ ᴀʀᴜs</bold></gradient><aqua>!"));
        }

        // Cek Ikan Langka (urutkan dari peluang paling kecil / terlangka)
        List<FishModels.RareFish> sortedFishes = configManager.getFishes().values().stream()
                .sorted((a, b) -> Double.compare(a.getChance(), b.getChance()))
                .toList();

        for (FishModels.RareFish fish : sortedFishes) {
            double effectiveChance = fish.getChance() * multiplier;
            if (rng.nextDouble(100.0) < effectiveChance) {
                caughtItem.setItemStack(itemFactory.createRareFish(fish, 1));
                player.sendMessage(TextUtil.parse("<gold>★ LUAR BIASA! Kamu memancing " + fish.getName() + "<gold>!"));
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.1f);
                return;
            }
        }
    }

    private boolean consumeOneBait(Player player) {
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (itemFactory.isBait(item)) {
                if (item.getAmount() > 1) {
                    item.setAmount(item.getAmount() - 1);
                } else {
                    player.getInventory().setItem(i, null);
                }
                return true;
            }
        }
        return false;
    }
}

package id.my.javrock.fish;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;

public class SellFishManager {

    private final ConfigManager configManager;
    private final ItemFactory itemFactory;
    private Economy economy;
    private PlayerPointsAPI pointsAPI;

    public SellFishManager(ConfigManager configManager, ItemFactory itemFactory) {
        this.configManager = configManager;
        this.itemFactory = itemFactory;
        setupHooks();
    }

    private void setupHooks() {
        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                economy = rsp.getProvider();
            }
        }
        if (Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) {
            pointsAPI = PlayerPoints.getInstance().getAPI();
        }
    }

    public void sellAllFish(Player player) {
        double totalMoney = 0.0;
        int totalPoints = 0;
        int soldCount = 0;

        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item == null) continue;

            String fishId = itemFactory.getRareFishId(item);
            if (fishId == null) continue;

            FishModels.RareFish fish = configManager.getFishes().get(fishId);
            if (fish == null) continue;

            // Jangan jual ikan khusus trade pickaxe (Jantung Poseidon)
            if (fish.getSellMoney() <= 0 && fish.getSellPoints() <= 0) continue;

            int amt = item.getAmount();
            totalMoney += fish.getSellMoney() * amt;
            totalPoints += fish.getSellPoints() * amt;
            soldCount += amt;
            player.getInventory().setItem(i, null);
        }

        if (soldCount == 0) {
            player.sendMessage(TextUtil.parse("<red>Tidak ada ikan yang bisa dijual di inventory kamu! (Ikan Mythic hanya untuk ditukar di NPC)."));
            return;
        }

        if (totalMoney > 0 && economy != null) {
            economy.depositPlayer(player, totalMoney);
        }
        if (totalPoints > 0 && pointsAPI != null) {
            pointsAPI.give(player.getUniqueId(), totalPoints);
        }

        player.sendMessage(TextUtil.parse(
                "<green>✔ Berhasil menjual <white>" + soldCount + "x ikan langka<green>! " +
                "Hadiah: <gold>$" + String.format("%.0f", totalMoney) +
                " <gray>& <aqua>" + totalPoints + " Points"
        ));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.2f);
    }
}

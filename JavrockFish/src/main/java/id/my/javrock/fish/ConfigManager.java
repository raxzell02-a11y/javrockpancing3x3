package id.my.javrock.fish;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private final JavaPlugin plugin;
    private final Map<Integer, FishModels.RodTier> rods = new LinkedHashMap<>();
    private final Map<String, FishModels.RareFish> fishes = new LinkedHashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration cfg = plugin.getConfig();

        rods.clear();
        ConfigurationSection tierSec = cfg.getConfigurationSection("rods.tiers");
        if (tierSec != null) {
            for (String key : tierSec.getKeys(false)) {
                int tier = Integer.parseInt(key);
                ConfigurationSection s = tierSec.getConfigurationSection(key);
                if (s == null) continue;

                String name = s.getString("name", "Rod Tier " + tier);
                int upgradeCost = s.getInt("upgrade-cost-next", 16);
                double rareBonus = s.getDouble("rare-bonus", 0.0);
                List<String> lore = s.getStringList("lore");

                Map<Enchantment, Integer> enchants = new HashMap<>();
                ConfigurationSection enchSec = s.getConfigurationSection("enchantments");
                if (enchSec != null) {
                    for (String enchName : enchSec.getKeys(false)) {
                        Enchantment ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(enchName.toLowerCase()));
                        if (ench != null) {
                            enchants.put(ench, enchSec.getInt(enchName));
                        }
                    }
                }
                rods.put(tier, new FishModels.RodTier(tier, name, upgradeCost, rareBonus, lore, enchants));
            }
        }

        fishes.clear();
        ConfigurationSection fishSec = cfg.getConfigurationSection("fishes.list");
        if (fishSec != null) {
            for (String id : fishSec.getKeys(false)) {
                ConfigurationSection s = fishSec.getConfigurationSection(id);
                if (s == null) continue;

                String name = s.getString("name", id);
                Material mat = Material.matchMaterial(s.getString("material", "COD"));
                if (mat == null) mat = Material.COD;
                int cmd = s.getInt("custom-model-data", 0);
                double chance = s.getDouble("chance", 1.0);
                double sellMoney = s.getDouble("sell-money", 0.0);
                int sellPoints = s.getInt("sell-points", 0);
                List<String> lore = s.getStringList("lore");

                fishes.put(id, new FishModels.RareFish(id, name, mat, cmd, chance, sellMoney, sellPoints, lore));
            }
        }
    }

    public FileConfiguration getConfig() {
        return plugin.getConfig();
    }

    public String getNpcName() {
        return getConfig().getString("npc.name", "<aqua>Nelayan Javrock");
    }

    public String getNpcTradeTitle() {
        return getConfig().getString("npc.trade-title", "<aqua>Trade Pancingan");
    }

    public int getMaxRodTier() {
        return getConfig().getInt("rods.max-tier", 5);
    }

    public int getUpgradeCost(int fromTier) {
        FishModels.RodTier tier = rods.get(fromTier);
        return tier != null ? tier.getUpgradeCostNext() : 16;
    }

    public Map<Integer, FishModels.RodTier> getRods() {
        return rods;
    }

    public Map<String, FishModels.RareFish> getFishes() {
        return fishes;
    }

    public double getCrystalDropChance() {
        return getConfig().getDouble("fishes.crystal_drop_chance", 18.0);
    }

    public boolean isBaitTradeEnabled() {
        return getConfig().getBoolean("trades.bait-trade.enabled", true);
    }

    public int getBaitTradeCrystalCost() {
        return getConfig().getInt("trades.bait-trade.crystal-cost", 4);
    }

    public int getBaitTradeResultAmount() {
        return getConfig().getInt("trades.bait-trade.result-amount", 8);
    }

    public boolean isPickaxeTradeEnabled() {
        return getConfig().getBoolean("trades.pickaxe-trade.enabled", true);
    }

    public String getPickaxeTradeFishId() {
        return getConfig().getString("trades.pickaxe-trade.required-fish-id", "poseidon_heartfish");
    }

    public int getPickaxeTradeFishAmount() {
        return getConfig().getInt("trades.pickaxe-trade.required-fish-amount", 1);
    }

    public long getBlastPickaxeDurationMillis() {
        long sec = Math.max(345600L, getConfig().getLong("items.blast-pickaxe.duration-seconds", 345600L));
        return sec * 1000L;
    }
}

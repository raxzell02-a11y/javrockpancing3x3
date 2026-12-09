package id.my.javrock.fish;

import org.bukkit.Location;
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
    private Location pos1;
    private Location pos2;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadAll();
    }

    public void loadAll() {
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
                String gradStart = s.getString("gradient-start", "#00d2ff");
                String gradEnd = s.getString("gradient-end", "#3a7bd5");
                double price = s.getDouble("price", 0.0);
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
                rods.put(tier, new FishModels.RodTier(tier, name, gradStart, gradEnd, price, upgradeCost, rareBonus, lore, enchants));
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
                int tier = s.getInt("tier", 1);
                int minRodTier = s.getInt("min-rod-tier", 1);
                double chance = s.getDouble("chance", 1.0);
                double sellMoney = s.getDouble("sell-money", s.getDouble("price", 0.0));
                int sellPoints = s.getInt("sell-points", s.getInt("points", 0));
                boolean sellable = s.getBoolean("sellable", sellMoney > 0 || sellPoints > 0);
                String gradStart = s.getString("gradient-start", "#00d2ff");
                String gradEnd = s.getString("gradient-end", "#3a7bd5");
                List<String> lore = s.getStringList("lore");

                fishes.put(id, new FishModels.RareFish(id, name, mat, cmd, tier, minRodTier, chance, sellMoney, sellPoints, sellable, gradStart, gradEnd, lore));
            }
        }
    }

    public void reload() {
        loadAll();
    }

    public void setPos1(Location loc) {
        this.pos1 = loc != null ? loc.clone() : null;
    }

    public void setPos2(Location loc) {
        this.pos2 = loc != null ? loc.clone() : null;
    }

    public Location getPos1() {
        return pos1;
    }

    public Location getPos2() {
        return pos2;
    }

    public void clearZone() {
        this.pos1 = null;
        this.pos2 = null;
    }

    public FileConfiguration getConfig() {
        return plugin.getConfig();
    }

    public String getMainGuiTitle() {
        return getConfig().getString("gui.main-title", "<gradient:#00d2ff:#3a7bd5><bold>ᴊᴀᴠʀᴏᴄᴋ ꜰɪsʜɪɴɢ</bold></gradient>");
    }

    public String getFishGuiTitle() {
        return getConfig().getString("gui.fish-title", "<gradient:#00d2ff:#3a7bd5><bold>ᴅᴀꜰᴛᴀʀ ɪᴋᴀɴ ʟᴀɴɢᴋᴀ</bold></gradient>");
    }

    public String getNpcName() {
        return getConfig().getString("npc.name", "<aqua>Nelayan Javrock");
    }

    public String getNpcTradeTitle() {
        return getConfig().getString("npc.trade-title", "<aqua>Trade Pancingan");
    }

    public String getUpgradeItemName() {
        return getConfig().getString("items.upgrade-crystal.name", "<gradient:#38ef7d:#11998e><bold>ᴍᴜᴛɪᴀʀᴀ ᴀʀᴜs</bold></gradient>");
    }

    public String getUpgradeItemGradStart() {
        return getConfig().getString("items.upgrade-crystal.gradient-start", "#38ef7d");
    }

    public String getUpgradeItemGradEnd() {
        return getConfig().getString("items.upgrade-crystal.gradient-end", "#11998e");
    }

    public double getBaitUnitPrice() {
        return getConfig().getDouble("items.bait.unit-price", 50.0);
    }

    public String getPointsGiveCommand() {
        return getConfig().getString("points.give-command", "points give %player% %amount%");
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

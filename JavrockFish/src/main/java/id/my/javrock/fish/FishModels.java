package id.my.javrock.fish;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.List;
import java.util.Map;

public class FishModels {

    public static class RodTier {
        private final int tier;
        private final String name;
        private final int upgradeCostNext;
        private final double rareBonus;
        private final List<String> lore;
        private final Map<Enchantment, Integer> enchantments;

        public RodTier(int tier, String name, int upgradeCostNext, double rareBonus,
                       List<String> lore, Map<Enchantment, Integer> enchantments) {
            this.tier = tier;
            this.name = name;
            this.upgradeCostNext = upgradeCostNext;
            this.rareBonus = rareBonus;
            this.lore = lore;
            this.enchantments = enchantments;
        }

        public int getTier() { return tier; }
        public String getName() { return name; }
        public int getUpgradeCostNext() { return upgradeCostNext; }
        public double getRareBonus() { return rareBonus; }
        public List<String> getLore() { return lore; }
        public Map<Enchantment, Integer> getEnchantments() { return enchantments; }
    }

    public static class RareFish {
        private final String id;
        private final String name;
        private final Material material;
        private final int customModelData;
        private final double chance;
        private final double sellMoney;
        private final int sellPoints;
        private final List<String> lore;

        public RareFish(String id, String name, Material material, int customModelData,
                        double chance, double sellMoney, int sellPoints, List<String> lore) {
            this.id = id;
            this.name = name;
            this.material = material;
            this.customModelData = customModelData;
            this.chance = chance;
            this.sellMoney = sellMoney;
            this.sellPoints = sellPoints;
            this.lore = lore;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public Material getMaterial() { return material; }
        public int getCustomModelData() { return customModelData; }
        public double getChance() { return chance; }
        public double getSellMoney() { return sellMoney; }
        public int getSellPoints() { return sellPoints; }
        public List<String> getLore() { return lore; }
    }
}

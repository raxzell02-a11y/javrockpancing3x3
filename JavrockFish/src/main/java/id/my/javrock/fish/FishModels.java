package id.my.javrock.fish;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.List;
import java.util.Map;

public class FishModels {

    public static class RodTier {
        private final int tier;
        private final String name;
        private final String gradientStart;
        private final String gradientEnd;
        private final double price;
        private final int upgradeCostNext;
        private final double rareBonus;
        private final List<String> lore;
        private final Map<Enchantment, Integer> enchantments;

        public RodTier(int tier, String name, String gradientStart, String gradientEnd,
                       double price, int upgradeCostNext, double rareBonus,
                       List<String> lore, Map<Enchantment, Integer> enchantments) {
            this.tier = tier;
            this.name = name;
            this.gradientStart = gradientStart;
            this.gradientEnd = gradientEnd;
            this.price = price;
            this.upgradeCostNext = upgradeCostNext;
            this.rareBonus = rareBonus;
            this.lore = lore;
            this.enchantments = enchantments;
        }

        public int tier() { return tier; }
        public int getTier() { return tier; }
        public String name() { return name; }
        public String getName() { return name; }
        public String gradientStart() { return gradientStart; }
        public String getGradientStart() { return gradientStart; }
        public String gradientEnd() { return gradientEnd; }
        public String getGradientEnd() { return gradientEnd; }
        public double price() { return price; }
        public double getPrice() { return price; }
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
        private final int tier;
        private final int minRodTier;
        private final double chance;
        private final double price;
        private final int points;
        private final boolean sellable;
        private final String gradientStart;
        private final String gradientEnd;
        private final List<String> lore;

        public RareFish(String id, String name, Material material, int customModelData,
                        int tier, int minRodTier, double chance, double price, int points,
                        boolean sellable, String gradientStart, String gradientEnd,
                        List<String> lore) {
            this.id = id;
            this.name = name;
            this.material = material;
            this.customModelData = customModelData;
            this.tier = tier;
            this.minRodTier = minRodTier;
            this.chance = chance;
            this.price = price;
            this.points = points;
            this.sellable = sellable;
            this.gradientStart = gradientStart;
            this.gradientEnd = gradientEnd;
            this.lore = lore;
        }

        public String id() { return id; }
        public String getId() { return id; }
        public String getName() { return name; }
        public Material getMaterial() { return material; }
        public int getCustomModelData() { return customModelData; }
        public int tier() { return tier; }
        public int getTier() { return tier; }
        public int minRodTier() { return minRodTier; }
        public int getMinRodTier() { return minRodTier; }
        public double getChance() { return chance; }
        public double price() { return price; }
        public double getSellMoney() { return price; }
        public int points() { return points; }
        public int getSellPoints() { return points; }
        public boolean sellable() { return sellable; }
        public boolean isSellable() { return sellable; }
        public String gradientStart() { return gradientStart; }
        public String gradientEnd() { return gradientEnd; }
        public List<String> getLore() { return lore; }
    }
}

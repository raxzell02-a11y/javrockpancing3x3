package id.my.javrock.fish;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ItemFactory {

    public static final long FOUR_DAYS_MILLIS = 4L * 24L * 60L * 60L * 1000L;

    private final ConfigManager configManager;
    public final NamespacedKey fishNpcKey;
    public final NamespacedKey rodTierKey;
    public final NamespacedKey crystalKey;
    public final NamespacedKey baitKey;
    public final NamespacedKey rareFishIdKey;
    public final NamespacedKey blastPickaxeKey;
    public final NamespacedKey blastExpireKey;

    public ItemFactory(JavaPlugin plugin, ConfigManager configManager) {
        this.configManager = configManager;
        this.fishNpcKey = new NamespacedKey(plugin, "fish_npc");
        this.rodTierKey = new NamespacedKey(plugin, "rod_tier");
        this.crystalKey = new NamespacedKey(plugin, "upgrade_crystal");
        this.baitKey = new NamespacedKey(plugin, "fish_bait");
        this.rareFishIdKey = new NamespacedKey(plugin, "rare_fish_id");
        this.blastPickaxeKey = new NamespacedKey(plugin, "blast_pickaxe");
        this.blastExpireKey = new NamespacedKey(plugin, "blast_expire_at");
    }

    public ItemStack createRod(FishModels.RodTier rod) {
        if (rod == null) return new ItemStack(Material.FISHING_ROD);

        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.parse(rod.getName()));

        List<Component> lore = new ArrayList<>();
        for (String line : rod.getLore()) {
            lore.add(TextUtil.parse(line));
        }
        meta.lore(lore);

        for (Map.Entry<Enchantment, Integer> entry : rod.getEnchantments().entrySet()) {
            meta.addEnchant(entry.getKey(), entry.getValue(), true);
        }
        meta.getPersistentDataContainer().set(rodTierKey, PersistentDataType.INTEGER, rod.getTier());
        item.setItemMeta(meta);
        return item;
    }

    public int getRodTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer tier = item.getItemMeta().getPersistentDataContainer().get(rodTierKey, PersistentDataType.INTEGER);
        return tier != null ? tier : 0;
    }

    public ItemStack createUpgradeCrystal(int amount) {
        String name = configManager.getConfig().getString("items.upgrade-crystal.name", "<aqua>Mutiara Arus");
        Material mat = Material.matchMaterial(configManager.getConfig().getString("items.upgrade-crystal.material", "NAUTILUS_SHELL"));
        if (mat == null) mat = Material.NAUTILUS_SHELL;
        int cmd = configManager.getConfig().getInt("items.upgrade-crystal.custom-model-data", 2001);

        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.parse(name));
        if (cmd > 0) meta.setCustomModelData(cmd);

        List<Component> lore = new ArrayList<>();
        for (String line : configManager.getConfig().getStringList("items.upgrade-crystal.lore")) {
            lore.add(TextUtil.parse(line));
        }
        meta.lore(lore);
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(crystalKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createBait(int amount) {
        String name = configManager.getConfig().getString("items.bait.name", "<yellow>Umpan Pancingan");
        Material mat = Material.matchMaterial(configManager.getConfig().getString("items.bait.material", "PRISMARINE_CRYSTALS"));
        if (mat == null) mat = Material.PRISMARINE_CRYSTALS;
        int cmd = configManager.getConfig().getInt("items.bait.custom-model-data", 2002);

        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.parse(name));
        if (cmd > 0) meta.setCustomModelData(cmd);

        List<Component> lore = new ArrayList<>();
        for (String line : configManager.getConfig().getStringList("items.bait.lore")) {
            lore.add(TextUtil.parse(line));
        }
        meta.lore(lore);
        meta.getPersistentDataContainer().set(baitKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    public boolean isBait(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte b = item.getItemMeta().getPersistentDataContainer().get(baitKey, PersistentDataType.BYTE);
        return b != null && b == (byte) 1;
    }

    public ItemStack createRareFish(FishModels.RareFish fish, int amount) {
        ItemStack item = new ItemStack(fish.getMaterial(), amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.parse(fish.getName()));
        if (fish.getCustomModelData() > 0) meta.setCustomModelData(fish.getCustomModelData());

        List<Component> lore = new ArrayList<>();
        for (String line : fish.getLore()) {
            lore.add(TextUtil.parse(line));
        }
        meta.lore(lore);
        meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(rareFishIdKey, PersistentDataType.STRING, fish.getId());
        item.setItemMeta(meta);
        return item;
    }

    public String getRareFishId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(rareFishIdKey, PersistentDataType.STRING);
    }

    public String getFishId(ItemStack item) {
        return getRareFishId(item);
    }

    public ItemStack createBlastPickaxe() {
        String name = configManager.getConfig().getString("items.blast-pickaxe.name", "<red>Pickaxe Blast Lv.1 (3x3)");
        Material mat = Material.matchMaterial(configManager.getConfig().getString("items.blast-pickaxe.material", "NETHERITE_PICKAXE"));
        if (mat == null) mat = Material.NETHERITE_PICKAXE;
        int cmd = configManager.getConfig().getInt("items.blast-pickaxe.custom-model-data", 3001);

        ItemStack item = new ItemStack(mat, 1);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.parse(name));
        if (cmd > 0) meta.setCustomModelData(cmd);

        List<Component> lore = new ArrayList<>();
        for (String line : configManager.getConfig().getStringList("items.blast-pickaxe.lore")) {
            lore.add(TextUtil.parse(line));
        }
        meta.lore(lore);
        meta.addEnchant(Enchantment.EFFICIENCY, 5, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.getPersistentDataContainer().set(blastPickaxeKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    public boolean isBlastPickaxe(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return false;
        Byte b = item.getItemMeta().getPersistentDataContainer().get(blastPickaxeKey, PersistentDataType.BYTE);
        return b != null && b == (byte) 1;
    }

    public void activateBlastPickaxeIfNeeded(ItemStack item) {
        if (!isBlastPickaxe(item)) return;
        ItemMeta meta = item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(blastExpireKey, PersistentDataType.LONG)) {
            long duration = Math.max(FOUR_DAYS_MILLIS, configManager.getBlastPickaxeDurationMillis());
            long expireAt = System.currentTimeMillis() + duration;
            meta.getPersistentDataContainer().set(blastExpireKey, PersistentDataType.LONG, expireAt);

            List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            String formatted = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(expireAt));
            lore.add(TextUtil.parse("<yellow>⌛ Hancur pada: <white>" + formatted + " WIB"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
    }

    public boolean isBlastPickaxeExpired(ItemStack item) {
        if (!isBlastPickaxe(item)) return false;
        ItemMeta meta = item.getItemMeta();
        Long expireAt = meta.getPersistentDataContainer().get(blastExpireKey, PersistentDataType.LONG);
        return expireAt != null && System.currentTimeMillis() >= expireAt;
    }
}

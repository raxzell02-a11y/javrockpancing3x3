package id.my.javrock.fish;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.ArrayList;
import java.util.List;

public class GuiManager implements Listener {

    private final JavrockFish plugin;
    private final ConfigManager configManager;
    private final NamespacedKey tierKey;

    public GuiManager(JavrockFish plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.tierKey = new NamespacedKey(plugin, "upgrade_tier");
    }

    public static class UpgradeMenuHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }
    }

    public void openUpgradeMenu(Player player) {
        UpgradeMenuHolder holder = new UpgradeMenuHolder();
        Component title = TextUtil.gradientSmallCaps("Javrock Fish Upgrade", "#0A2472", "#00D2FF");
        Inventory inv = Bukkit.createInventory(holder, 27, title);
        holder.setInventory(inv);

        // Contoh tier kelipatan 10 sampai 60 (sesuaikan dengan config/logika kamu)
        int[] tiers = {10, 20, 30, 40, 50, 60};
        int slot = 10;

        for (int tier : tiers) {
            if (slot == 13) {
                slot = 14;
            }
            inv.setItem(slot, createTierItem(tier));
            slot++;
        }

        ItemStack filler = createFiller();
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }

        player.openInventory(inv);
    }

    private ItemStack createTierItem(int tier) {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        String tierStr = String.valueOf(tier);
        String costStr = String.valueOf(tier); // contoh biaya Kerang Olympus = tier

        meta.displayName(TextUtil.parse(
                "<gradient:#00D2FF:#0A2472><b>Pancing Tier " + tierStr + "</b></gradient>"
        ));

        List<String> rawLore = new ArrayList<>();
        rawLore.add("<gray>Level / Tier: <aqua>" + tierStr);
        rawLore.add("<gray>Biaya: <gold>" + costStr + "x Kerang Olympus");
        rawLore.add("");
        rawLore.add("<yellow>Klik untuk meng-upgrade pancing!");

        List<Component> loreComponents = new ArrayList<>();
        for (String line : rawLore) {
            String formatted = line
                    .replace("%tier%", tierStr)
                    .replace("%cost%", costStr);
            loreComponents.add(TextUtil.parse(formatted));
        }
        meta.lore(loreComponents);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(tierKey, PersistentDataType.INTEGER, tier);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFiller() {
        ItemStack pane = new ItemStack(Material.BLUE_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.empty());
            pane.setItemMeta(meta);
        }
        return pane;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof UpgradeMenuHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }

        ItemMeta meta = clicked.getItemMeta();
        if (meta == null) {
            return;
        }

        Integer tier = meta.getPersistentDataContainer().get(tierKey, PersistentDataType.INTEGER);
        if (tier == null) {
            return;
        }

        String tierStr = String.valueOf(tier);
        player.sendMessage(TextUtil.parse("<aqua>Kamu memilih Tier <white>" + tierStr + "</white>."));
    }
}

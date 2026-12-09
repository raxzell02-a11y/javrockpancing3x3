package id.my.javrock.fish;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BlastPickaxeListener implements Listener {

    private final ItemFactory itemFactory;
    private final Set<UUID> breaking3x3 = new HashSet<>();

    public BlastPickaxeListener(JavaPlugin plugin, ItemFactory itemFactory) {
        this.itemFactory = itemFactory;

        // Pengecekan berkala setiap 30 detik untuk semua player online
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                cleanExpiredItems(player.getInventory(), player);
                cleanExpiredItems(player.getEnderChest(), player);
            }
        }, 600L, 600L);
    }

    public void cleanExpiredItems(Inventory inv, Player notifyPlayer) {
        if (inv == null) return;
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (itemFactory.isBlastPickaxeExpired(item)) {
                inv.setItem(i, null);
                if (notifyPlayer != null) {
                    notifyPlayer.sendMessage(TextUtil.parse("<red>✖ Pickaxe Blast Lv.1 (3x3) milikmu telah habis durasi 4 harinya dan hancur!"));
                    notifyPlayer.playSound(notifyPlayer.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 0.8f);
                }
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        cleanExpiredItems(event.getPlayer().getInventory(), event.getPlayer());
        cleanExpiredItems(event.getPlayer().getEnderChest(), event.getPlayer());
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        Player p = (event.getPlayer() instanceof Player player) ? player : null;
        cleanExpiredItems(event.getInventory(), p);
        if (p != null) {
            cleanExpiredItems(p.getInventory(), p);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (itemFactory.isBlastPickaxeExpired(event.getCurrentItem())) {
            event.setCurrentItem(null);
            event.setCancelled(true);
        }
        if (itemFactory.isBlastPickaxeExpired(event.getCursor())) {
            event.getWhoClicked().setItemOnCursor(null);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHopperMove(InventoryMoveItemEvent event) {
        if (itemFactory.isBlastPickaxeExpired(event.getItem())) {
            event.setItem(new ItemStack(Material.AIR));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(ItemSpawnEvent event) {
        Item entity = event.getEntity();
        if (itemFactory.isBlastPickaxeExpired(entity.getItemStack())) {
            entity.remove();
        }
    }

    @EventHandler
    public void onHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getNewSlot());
        if (itemFactory.isBlastPickaxeExpired(item)) {
            player.getInventory().setItem(event.getNewSlot(), null);
            player.sendMessage(TextUtil.parse("<red>✖ Pickaxe Blast Lv.1 (3x3) milikmu telah habis durasi 4 harinya dan hancur!"));
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 0.8f);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (itemFactory.isBlastPickaxeExpired(item)) {
            event.setCancelled(true);
            event.getPlayer().getInventory().remove(item);
            event.getPlayer().sendMessage(TextUtil.parse("<red>✖ Pickaxe Blast Lv.1 (3x3) milikmu telah habis durasi 4 harinya dan hancur!"));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (breaking3x3.contains(player.getUniqueId())) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!itemFactory.isBlastPickaxe(tool)) return;

        if (itemFactory.isBlastPickaxeExpired(tool)) {
            event.setCancelled(true);
            player.getInventory().setItemInMainHand(null);
            player.sendMessage(TextUtil.parse("<red>✖ Pickaxe Blast Lv.1 (3x3) milikmu telah habis durasi 4 harinya dan hancur!"));
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 0.8f);
            return;
        }

        Block center = event.getBlock();
        BlockFace face = getPlayerFacingAxis(player);

        breaking3x3.add(player.getUniqueId());
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    Block target = getRelative3x3(center, face, a, b);
                    if (target.getType().isAir() || target.getType() == Material.BEDROCK || target.isLiquid()) continue;
                    player.breakBlock(target);
                }
            }
        } finally {
            breaking3x3.remove(player.getUniqueId());
        }
    }

    private BlockFace getPlayerFacingAxis(Player player) {
        float pitch = player.getLocation().getPitch();
        if (pitch > 50 || pitch < -50) return BlockFace.UP;
        return player.getFacing();
    }

    private Block getRelative3x3(Block center, BlockFace face, int a, int b) {
        return switch (face) {
            case UP, DOWN -> center.getRelative(a, 0, b);
            case NORTH, SOUTH -> center.getRelative(a, b, 0);
            default -> center.getRelative(0, b, a);
        };
    }
}

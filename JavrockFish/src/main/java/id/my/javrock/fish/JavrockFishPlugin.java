package id.my.javrock.fish;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class JavrockFishPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private ItemFactory itemFactory;
    private NpcTradeManager npcTradeManager;
    private SellFishManager sellFishManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.itemFactory = new ItemFactory(this, configManager);
        this.npcTradeManager = new NpcTradeManager(configManager, itemFactory);
        this.sellFishManager = new SellFishManager(configManager, itemFactory);

        Bukkit.getPluginManager().registerEvents(npcTradeManager, this);
        Bukkit.getPluginManager().registerEvents(new BlastPickaxeListener(this, itemFactory), this);
        Bukkit.getPluginManager().registerEvents(new FishingListener(configManager, itemFactory), this);

        getLogger().info("JavrockFish berhasil diaktifkan!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("jualikan")) {
            if (!(sender instanceof Player player)) return true;
            sellFishManager.sellAllFish(player);
            return true;
        }

        if (cmd.equals("fishnpc")) {
            if (!(sender instanceof Player player)) return true;
            if (args.length > 0 && args[0].equalsIgnoreCase("remove")) {
                int removed = npcTradeManager.removeNearbyFishNpcs(player.getLocation(), 10.0);
                player.sendMessage(TextUtil.parse("<yellow>Menghapus " + removed + " NPC Nelayan di sekitar kamu."));
                return true;
            }
            npcTradeManager.spawnFishNpc(player.getLocation());
            player.sendMessage(TextUtil.parse("<green>NPC Villager Upgrade & Trade Pancingan berhasil dibuat di posisimu! Gunakan /fishnpc remove untuk menghapus."));
            return true;
        }

        if (cmd.equals("jfish")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                configManager.reload();
                sender.sendMessage(TextUtil.parse("<green>Konfigurasi JavrockFish berhasil di-reload!"));
                return true;
            }
            if (sender instanceof Player player && args.length > 0 && args[0].equalsIgnoreCase("give")) {
                if (args.length >= 2) {
                    switch (args[1].toLowerCase()) {
                        case "rod5" -> player.getInventory().addItem(itemFactory.createRod(configManager.getRods().get(5)));
                        case "crystal" -> player.getInventory().addItem(itemFactory.createUpgradeCrystal(16));
                        case "pickaxe" -> {
                            ItemStack p = itemFactory.createBlastPickaxe();
                            itemFactory.activateBlastPickaxeIfNeeded(p);
                            player.getInventory().addItem(p);
                        }
                        default -> {
                            FishModels.RareFish rf = configManager.getFishes().get(args[1].toLowerCase());
                            if (rf != null) {
                                player.getInventory().addItem(itemFactory.createRareFish(rf, 1));
                            }
                        }
                    }
                    player.sendMessage(TextUtil.parse("<green>Item diberikan!"));
                }
                return true;
            }
            sender.sendMessage(TextUtil.parse("<yellow>Gunakan: /jfish reload | /jfish give <rod5|crystal|pickaxe|leviathan_scale|celestial_koi|poseidon_heartfish>"));
            return true;
        }

        return false;
    }
}

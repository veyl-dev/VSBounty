package studio.veyl.vsbounty.menu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import studio.veyl.vsbounty.VSBountyPlugin;
import studio.veyl.vsbounty.manager.BountyManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class BountyMenu {
    private final VSBountyPlugin plugin;
    private final BountyManager manager;

    public BountyMenu(VSBountyPlugin plugin, BountyManager manager) {
        this.plugin = plugin; this.manager = manager;
    }

    public void open(Player player, int page) {
        int rows = Math.max(3, Math.min(6, plugin.getConfig().getInt("settings.gui.rows", 6)));
        int size = rows * 9;
        String title = plugin.color(plugin.getConfig().getString("settings.gui.title", "&8Bounties"));
        Inventory inventory = Bukkit.createInventory(null, size, title);
        Material filler = Material.matchMaterial(plugin.getConfig().getString("settings.gui.filler-material", "GRAY_STAINED_GLASS_PANE"));
        if (filler == null) filler = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack pane = new ItemStack(filler);
        ItemMeta paneMeta = pane.getItemMeta();
        paneMeta.displayName(net.kyori.adventure.text.Component.empty());
        pane.setItemMeta(paneMeta);
        for (int slot = 0; slot < size; slot++) {
            if (slot < 9 || slot >= size - 9 || slot % 9 == 0 || slot % 9 == 8) inventory.setItem(slot, pane);
        }

        List<Map.Entry<UUID, Double>> active = manager.all().entrySet().stream().filter(e -> e.getValue() > 0).toList();
        int[] slots = contentSlots(rows);
        int pageSize = slots.length;
        int maxPage = Math.max(0, (active.size() - 1) / pageSize);
        int safePage = Math.max(0, Math.min(page, maxPage));
        for (int i = 0; i < pageSize; i++) {
            int index = safePage * pageSize + i;
            if (index >= active.size()) break;
            Map.Entry<UUID, Double> entry = active.get(index);
            OfflinePlayer target = Bukkit.getOfflinePlayer(entry.getKey());
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(target);
            String name = target.getName() == null ? "Unknown Player" : target.getName();
            meta.displayName(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection()
                    .deserialize(plugin.color(plugin.getConfig().getString("settings.gui.head-name", "&c%player%").replace("%player%", name))));
            List<String> lore = plugin.getConfig().getStringList("settings.gui.head-lore");
            List<net.kyori.adventure.text.Component> components = new ArrayList<>();
            for (String line : lore) components.add(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection()
                    .deserialize(plugin.color(line.replace("%player%", name).replace("%amount%", plugin.formatAmount(entry.getValue())))));
            meta.lore(components);
            head.setItemMeta(meta);
            inventory.setItem(slots[i], head);
        }
        player.openInventory(inventory);
    }

    private int[] contentSlots(int rows) {
        List<Integer> result = new ArrayList<>();
        for (int row = 1; row < rows - 1; row++)
            for (int column = 1; column < 8; column++) result.add(row * 9 + column);
        return result.stream().mapToInt(Integer::intValue).toArray();
    }
}
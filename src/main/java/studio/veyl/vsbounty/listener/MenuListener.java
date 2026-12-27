package studio.veyl.vsbounty.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import studio.veyl.vsbounty.VSBountyPlugin;

public final class MenuListener implements Listener {
    private final VSBountyPlugin plugin;
    public MenuListener(VSBountyPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String title = plugin.color(plugin.getConfig().getString("settings.gui.title", "&8Bounties"));
        if (event.getView().getTitle().equals(title)) event.setCancelled(true);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        String title = plugin.color(plugin.getConfig().getString("settings.gui.title", "&8Bounties"));
        if (event.getView().getTitle().equals(title)) event.setCancelled(true);
    }
}
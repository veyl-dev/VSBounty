package studio.veyl.vsbounty.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import studio.veyl.vsbounty.VSBountyPlugin;
import studio.veyl.vsbounty.manager.BountyManager;

public final class BountyListener implements Listener {
    private final VSBountyPlugin plugin;
    private final BountyManager manager;

    public BountyListener(VSBountyPlugin plugin, BountyManager manager) {
        this.plugin = plugin; this.manager = manager;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) return;
        double reward = manager.get(victim.getUniqueId());
        if (reward <= 0) return;

        var transaction = plugin.economy().depositPlayer(killer, reward);
        if (!transaction.transactionSuccess()) {
            killer.sendMessage(plugin.message("economy-unavailable"));
            return;
        }
        manager.remove(victim.getUniqueId());
        Bukkit.broadcastMessage(plugin.message("bounty-claimed")
                .replace("%claimer%", killer.getName()).replace("%target%", victim.getName())
                .replace("%amount%", plugin.formatAmount(reward)));
    }
}
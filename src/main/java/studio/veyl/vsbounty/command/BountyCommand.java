package studio.veyl.vsbounty.command;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import studio.veyl.vsbounty.VSBountyPlugin;
import studio.veyl.vsbounty.manager.BountyManager;
import studio.veyl.vsbounty.menu.BountyMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class BountyCommand implements CommandExecutor, TabCompleter {
    private final VSBountyPlugin plugin;
    private final BountyManager manager;
    private final BountyMenu menu;

    public BountyCommand(VSBountyPlugin plugin, BountyManager manager, BountyMenu menu) {
        this.plugin = plugin; this.manager = manager; this.menu = menu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("vsbounty.use") && !(args.length > 0 && args[0].equalsIgnoreCase("reload") && sender.hasPermission("vsbounty.reload"))) {
            sender.sendMessage(plugin.message("no-permission")); return true;
        }
        if (args.length == 0) {
            if (!(sender instanceof Player player)) { sender.sendMessage(plugin.message("player-only")); return true; }
            menu.open(player, 0); return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("vsbounty.reload")) { sender.sendMessage(plugin.message("no-permission")); return true; }
            plugin.reloadConfig(); manager.load();
            sender.sendMessage(plugin.message("reload")); return true;
        }
        if (args[0].equalsIgnoreCase("add")) {
            if (!(sender instanceof Player player)) { sender.sendMessage(plugin.message("player-only")); return true; }
            if (args.length != 3) { sender.sendMessage(plugin.message("usage")); return true; }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (!target.hasPlayedBefore() && !target.isOnline()) { sender.sendMessage(plugin.message("player-not-found")); return true; }
            if (target.getUniqueId().equals(player.getUniqueId())) { sender.sendMessage(plugin.message("self-bounty")); return true; }
            double amount;
            try { amount = Double.parseDouble(args[2]); }
            catch (NumberFormatException exception) { sender.sendMessage(plugin.message("invalid-amount")); return true; }
            if (!Double.isFinite(amount) || amount <= 0) { sender.sendMessage(plugin.message("invalid-amount")); return true; }
            double minimum = plugin.getConfig().getDouble("settings.minimum-bounty", 10.0);
            if (amount < minimum) {
                sender.sendMessage(plugin.message("minimum-bounty").replace("%amount%", plugin.formatAmount(minimum))); return true;
            }
            if (!plugin.economy().has(player, amount)) { sender.sendMessage(plugin.message("insufficient-funds")); return true; }
            var response = plugin.economy().withdrawPlayer(player, amount);
            if (!response.transactionSuccess()) { sender.sendMessage(plugin.message("insufficient-funds")); return true; }
            manager.add(target.getUniqueId(), amount);
            String formatted = plugin.formatAmount(amount);
            Bukkit.broadcastMessage(plugin.message("bounty-placed")
                    .replace("%creator%", player.getName()).replace("%target%", target.getName() == null ? args[1] : target.getName())
                    .replace("%amount%", formatted));
            player.sendMessage(plugin.message("bounty-added-self").replace("%amount%", formatted)
                    .replace("%target%", target.getName() == null ? args[1] : target.getName()));
            return true;
        }
        sender.sendMessage(plugin.message("usage"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> choices = new ArrayList<>(List.of("add"));
            if (sender.hasPermission("vsbounty.reload")) choices.add("reload");
            return choices.stream().filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        return List.of();
    }
}
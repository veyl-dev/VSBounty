package studio.veyl.vsbounty;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import studio.veyl.vsbounty.command.BountyCommand;
import studio.veyl.vsbounty.listener.BountyListener;
import studio.veyl.vsbounty.manager.BountyManager;
import studio.veyl.vsbounty.menu.BountyMenu;

public final class VSBountyPlugin extends JavaPlugin {
    private Economy economy;
    private BountyManager bountyManager;
    private BountyMenu bountyMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!setupEconomy()) {
            getLogger().severe("Vault economy provider not found. VSBounty will be disabled.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        bountyManager = new BountyManager(this);
        bountyMenu = new BountyMenu(this, bountyManager);
        BountyCommand command = new BountyCommand(this, bountyManager, bountyMenu);
        getCommand("bounty").setExecutor(command);
        getCommand("bounty").setTabCompleter(command);
        Bukkit.getPluginManager().registerEvents(new BountyListener(this, bountyManager), this);
        Bukkit.getPluginManager().registerEvents(new studio.veyl.vsbounty.listener.MenuListener(this), this);
        getLogger().info("VSBounty enabled.");
    }

    @Override
    public void onDisable() {
        if (bountyManager != null) bountyManager.save();
    }

    private boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> registration = getServer().getServicesManager().getRegistration(Economy.class);
        if (registration == null) return false;
        economy = registration.getProvider();
        return economy != null;
    }

    public Economy economy() { return economy; }
    public BountyManager bountyManager() { return bountyManager; }
    public BountyMenu bountyMenu() { return bountyMenu; }

    public String message(String key) {
        String value = getConfig().getString("settings.messages." + key, "&cMissing message: " + key);
        return color(getConfig().getString("settings.messages.prefix", "") + value);
    }

    public String color(String input) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("&#([A-Fa-f0-9]{6})").matcher(input);
        StringBuffer converted = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder legacyHex = new StringBuilder("§x");
            for (char character : hex.toCharArray()) legacyHex.append('§').append(character);
            matcher.appendReplacement(converted, java.util.regex.Matcher.quoteReplacement(legacyHex.toString()));
        }
        matcher.appendTail(converted);
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', converted.toString());
    }

    public String formatAmount(double amount) {
        String symbol = getConfig().getString("settings.currency-symbol", "$");
        return symbol + String.format(java.util.Locale.US, "%,.2f", amount).replaceAll("\\.00$", "");
    }
}
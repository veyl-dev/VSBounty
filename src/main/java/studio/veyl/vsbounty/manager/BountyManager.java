package studio.veyl.vsbounty.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.OfflinePlayer;
import studio.veyl.vsbounty.VSBountyPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class BountyManager {
    private final VSBountyPlugin plugin;
    private final Map<UUID, Double> bounties = new LinkedHashMap<>();
    private final File file;

    public BountyManager(VSBountyPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "bounties.yml");
        load();
    }

    public synchronized double get(UUID uuid) { return bounties.getOrDefault(uuid, 0.0); }
    public synchronized Map<UUID, Double> all() { return Collections.unmodifiableMap(new LinkedHashMap<>(bounties)); }
    public synchronized boolean has(UUID uuid) { return get(uuid) > 0.0; }

    public synchronized void add(UUID uuid, double amount) {
        bounties.merge(uuid, amount, Double::sum);
        save();
    }

    public synchronized double remove(UUID uuid) {
        Double amount = bounties.remove(uuid);
        if (amount == null) return 0.0;
        save();
        return amount;
    }

    public synchronized void load() {
        bounties.clear();
        if (!file.exists()) return;
        YamlConfiguration data = YamlConfiguration.loadConfiguration(file);
        for (String key : data.getKeys(false)) {
            try {
                double amount = data.getDouble(key);
                UUID uuid = UUID.fromString(key);
                if (Double.isFinite(amount) && amount > 0) bounties.put(uuid, amount);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Skipping invalid bounty entry: " + key);
            }
        }
    }

    public synchronized void save() {
        YamlConfiguration data = new YamlConfiguration();
        bounties.forEach((uuid, amount) -> data.set(uuid.toString(), amount));
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save bounties.yml: " + exception.getMessage());
        }
    }

    public String playerName(UUID uuid) {
        OfflinePlayer player = plugin.getServer().getOfflinePlayer(uuid);
        String name = player.getName();
        return name == null ? uuid.toString() : name;
    }
}
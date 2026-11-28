package fr.crewcmoi.moderation.managers;

import fr.crewcmoi.Main;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MuteManager {
    private final Main plugin;
    private final File file;
    private final Set<UUID> mutedPlayers = ConcurrentHashMap.newKeySet();

    public MuteManager(Main plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "muted-players.yml");
        load();
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String value : config.getStringList("muted")) {
            try {
                mutedPlayers.add(UUID.fromString(value));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("UUID invalide dans muted-players.yml : " + value);
            }
        }
    }

    public boolean mute(UUID uuid) {
        if (!mutedPlayers.add(uuid)) return false;
        save();
        return true;
    }

    public boolean unmute(UUID uuid) {
        if (!mutedPlayers.remove(uuid)) return false;
        save();
        return true;
    }

    public boolean isMuted(UUID uuid) {
        return mutedPlayers.contains(uuid);
    }

    private synchronized void save() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("muted", mutedPlayers.stream().map(UUID::toString).sorted().toList());
        try {
            plugin.getDataFolder().mkdirs();
            config.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Impossible d'enregistrer muted-players.yml : " + exception.getMessage());
        }
    }
}

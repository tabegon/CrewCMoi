package fr.crewcmoi.admin;

import fr.crewcmoi.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class OfflineInventoryStore implements Listener {
    private final Main plugin;
    private final File file;
    private final YamlConfiguration data;

    public OfflineInventoryStore(Main plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "offline-inventories.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        saveSnapshot(event.getPlayer());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String base = "players." + player.getUniqueId();
        if (!data.getBoolean(base + ".pending-apply", false)) return;
        loadPlayerInventory(player.getUniqueId(), player);
        loadEnderChest(player.getUniqueId(), player);
        data.set(base + ".pending-apply", false);
        save();
        saveSnapshot(player);
    }

    public boolean hasSnapshot(UUID uuid) {
        return data.getBoolean("players." + uuid + ".snapshot", false) || Bukkit.getPlayer(uuid) != null;
    }

    public ItemStack getItem(UUID uuid, String path) {
        ItemStack item = data.getItemStack("players." + uuid + "." + path);
        return item == null ? null : item.clone();
    }

    public void saveAllOnline() {
        for (Player player : Bukkit.getOnlinePlayers()) saveSnapshot(player);
    }

    public void saveSnapshot(Player player) {
        UUID uuid = player.getUniqueId();
        String root = "players." + uuid;
        ItemStack[] storage = player.getInventory().getStorageContents();
        for (int i = 0; i < 36; i++) data.set(root + ".inventory.storage." + i, i < storage.length ? cloneItem(storage[i]) : null);
        ItemStack[] armor = player.getInventory().getArmorContents();
        for (int i = 0; i < 4; i++) data.set(root + ".inventory.armor." + i, i < armor.length ? cloneItem(armor[i]) : null);
        data.set(root + ".inventory.offhand", cloneItem(player.getInventory().getItemInOffHand()));
        data.set(root + ".snapshot", true);
        ItemStack[] ender = player.getEnderChest().getContents();
        for (int i = 0; i < 27; i++) data.set(root + ".ender." + i, i < ender.length ? cloneItem(ender[i]) : null);
        save();
    }

    public void saveEditor(UUID uuid, AdminPlayerInventoryHolder.Type type, org.bukkit.inventory.Inventory inventory) {
        String root = "players." + uuid;
        if (type == AdminPlayerInventoryHolder.Type.ENDER_CHEST) {
            for (int i = 0; i < 27; i++) data.set(root + ".ender." + i, cloneItem(inventory.getItem(i)));
        } else {
            for (int i = 0; i < 36; i++) data.set(root + ".inventory.storage." + i, cloneItem(inventory.getItem(i)));
            for (int i = 0; i < 4; i++) data.set(root + ".inventory.armor." + i, cloneItem(inventory.getItem(45 + i)));
            data.set(root + ".inventory.offhand", cloneItem(inventory.getItem(50)));
        }
        data.set(root + ".snapshot", true);
        data.set(root + ".pending-apply", Bukkit.getPlayer(uuid) == null);
        save();
    }

    public void loadPlayerInventory(UUID uuid, Player player) {
        String root = "players." + uuid + ".inventory";
        ItemStack[] storage = new ItemStack[36];
        for (int i = 0; i < 36; i++) storage[i] = getItem(uuid, "inventory.storage." + i);
        player.getInventory().setStorageContents(storage);
        ItemStack[] armor = new ItemStack[4];
        for (int i = 0; i < 4; i++) armor[i] = getItem(uuid, "inventory.armor." + i);
        player.getInventory().setArmorContents(armor);
        player.getInventory().setItemInOffHand(getItem(uuid, "inventory.offhand"));
        player.updateInventory();
    }

    public void loadEnderChest(UUID uuid, Player player) {
        ItemStack[] contents = new ItemStack[27];
        for (int i = 0; i < 27; i++) contents[i] = getItem(uuid, "ender." + i);
        player.getEnderChest().setContents(contents);
    }

    public void save() {
        try {
            plugin.getDataFolder().mkdirs();
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Impossible d'enregistrer les inventaires hors ligne : " + exception.getMessage());
        }
    }

    private ItemStack cloneItem(ItemStack item) {
        return item == null ? null : item.clone();
    }
}

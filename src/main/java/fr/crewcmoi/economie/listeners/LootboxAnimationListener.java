package fr.crewcmoi.economie.listeners;

import dev.lone.itemsadder.api.CustomStack;
import fr.crewcmoi.Main;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.GameMode;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class LootboxAnimationListener implements Listener {
    private final Main plugin;
    private final LootboxKeyTeleportListener keyTeleportListener;
    private final Map<UUID, AnimationState> activeAnimations = new HashMap<>();

    private static final class Reward {
        private final String key;
        private final String itemsAdderId;
        private final String displayName;
        private final Material fallbackMaterial;
        private final int fallbackModelData;
        private final boolean unbreakable;
        private Reward(String key, String itemsAdderId, String displayName,
                       Material fallbackMaterial, int fallbackModelData, boolean unbreakable) {
            this.key = key;
            this.itemsAdderId = itemsAdderId;
            this.displayName = displayName;
            this.fallbackMaterial = fallbackMaterial;
            this.fallbackModelData = fallbackModelData;
            this.unbreakable = unbreakable;
        }
    }

    private static final class AnimationState {
        private final UUID playerId;
        private final Reward reward;
        private final Location returnLocation;
        private Entity visual;
        private BukkitTask task;

        private AnimationState(UUID playerId, Reward reward, Location returnLocation) {
            this.playerId = playerId;
            this.reward = reward;
            this.returnLocation = returnLocation.clone();
        }
    }

    public LootboxAnimationListener(Main plugin, LootboxKeyTeleportListener keyTeleportListener) {
        this.plugin = plugin;
        this.keyTeleportListener = keyTeleportListener;
    }

    @EventHandler
    public void onLootboxNpcClick(NPCRightClickEvent event) {
        if (!plugin.getConfig().getBoolean("lootbox-teleport.animation.enabled", true)) return;
        int npcId = plugin.getConfig().getInt("lootbox-teleport.animation.npc-id", 11);
        if (event.getNPC().getId() != npcId) return;
        event.setCancelled(true);
        event.getClicker().sendMessage(ChatColor.GRAY + "La cinématique se lance automatiquement après l'utilisation d'une clé.");
    }

    public void startCinematic(Player player, Location returnLocation) {
        if (!plugin.getConfig().getBoolean("lootbox-teleport.animation.enabled", true)) return;
        if (activeAnimations.containsKey(player.getUniqueId())) return;
        Location animationLocation = getAnimationLocation();
        if (animationLocation == null || returnLocation == null || returnLocation.getWorld() == null) {
            player.sendMessage(ChatColor.RED + "La position de l'animation de lootbox est mal configurée.");
            return;
        }

        keyTeleportListener.consumeOpeningSession(player);
        List<Reward> rewards = getRewardPool();
        if (rewards.isEmpty()) {
            player.sendMessage(ChatColor.RED + "La pool de récompenses de la lootbox est vide ou invalide.");
            return;
        }
        Reward winner = rewards.get(ThreadLocalRandom.current().nextInt(rewards.size()));
        AnimationState state = new AnimationState(player.getUniqueId(), winner, returnLocation);
        activeAnimations.put(player.getUniqueId(), state);
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlying(false);
        if (!player.teleport(animationLocation)) {
            activeAnimations.remove(player.getUniqueId());
            player.setGameMode(GameMode.SURVIVAL);
            player.teleport(returnLocation);
            player.sendMessage(ChatColor.RED + "Impossible de rejoindre la salle de la cinématique.");
            return;
        }
        runConfiguredNpcAnimation("open");
        animateStage(state, animationLocation, 0);
    }

    @EventHandler
    public void freezeDuringAnimation(PlayerMoveEvent event) {
        if (!activeAnimations.containsKey(event.getPlayer().getUniqueId()) || event.getTo() == null) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getWorld() != to.getWorld() || from.getX() != to.getX()
                || from.getY() != to.getY() || from.getZ() != to.getZ()) {
            event.setTo(from);
        }
    }

    @EventHandler
    public void cleanupOnQuit(PlayerQuitEvent event) {
        AnimationState state = activeAnimations.remove(event.getPlayer().getUniqueId());
        if (state == null) return;
        if (state.task != null) state.task.cancel();
        removeVisual(state);
        event.getPlayer().teleport(state.returnLocation);
        event.getPlayer().setGameMode(GameMode.SURVIVAL);
        event.getPlayer().setFlying(false);
        runConfiguredNpcAnimation("close");
    }

    private void animateStage(AnimationState state, Location location, int stage) {
        if (stage < 4) {
            removeVisual(state);
            List<Reward> pool = getRewardPool();
            Reward preview = pool.get(stage % pool.size());
            spawnVisual(state, location, preview, stage);
            state.task = Bukkit.getScheduler().runTaskLater(plugin,
                    () -> animateStage(state, location, stage + 1), 10L);
            return;
        }

        removeVisual(state);
        spawnVisual(state, location, state.reward, 4);
        long revealDelay = Math.max(20L,
                plugin.getConfig().getLong("lootbox-teleport.animation.reveal-delay-ticks", 90L));
        state.task = Bukkit.getScheduler().runTaskLater(plugin, () -> finishAnimation(state, location), revealDelay);
    }

    private void finishAnimation(AnimationState state, Location location) {
        removeVisual(state);
        Player player = Bukkit.getPlayer(state.playerId);
        ItemStack reward = createRewardItem(state.reward);

        if (player != null && player.isOnline()) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(reward);
            for (ItemStack item : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), item);
            }
            player.teleport(state.returnLocation);
            player.setGameMode(GameMode.SURVIVAL);
            player.setFlying(false);
            player.sendMessage(ChatColor.GOLD + "Lootbox : " + ChatColor.YELLOW
                    + state.reward.displayName + ChatColor.GOLD + " !");
        } else {
            location.getWorld().dropItemNaturally(location, reward);
        }

        runConfiguredNpcAnimation("close");
        activeAnimations.remove(state.playerId);
    }

    private void spawnVisual(AnimationState state, Location playerLocation, Reward reward, int displayIndex) {
        Location location = getDisplayLocation(displayIndex);
        if (location == null) location = playerLocation;
        World world = location.getWorld();
        if (world == null) return;

        ItemStack stack = createRewardItem(reward);
        Location spawn = location.clone().add(0.0D, 0.5D, 0.0D);
        Item item = world.dropItem(spawn, stack);
        item.setCustomNameVisible(false);
        item.setPickupDelay(Math.max(0, plugin.getConfig().getInt(
                "lootbox-teleport.animation.item-display.pickup-delay", 1000)));
        item.setTicksLived(Math.max(0, plugin.getConfig().getInt("lootbox-teleport.animation.item-display.age", 5900)));
        item.setVelocity(new Vector(
                plugin.getConfig().getDouble("lootbox-teleport.animation.item-display.motion.x", 0.1D),
                plugin.getConfig().getDouble("lootbox-teleport.animation.item-display.motion.y", 0.22D),
                plugin.getConfig().getDouble("lootbox-teleport.animation.item-display.motion.z", -0.1D)
        ));

        TextDisplay text = world.spawn(spawn, TextDisplay.class, display -> {
            display.setBillboard(Display.Billboard.VERTICAL);
            display.setText("§l" + reward.displayName + "\n§r \n§6 2026 ᴇxᴄʟᴜꜱɪᴠᴇ");
            display.setBackgroundColor(Color.fromARGB(
                    plugin.getConfig().getInt("lootbox-teleport.animation.item-display.text-background", 16711680)));
            display.setTransformation(new Transformation(
                    new Vector3f(0.0F, 0.5F, 0.0F),
                    new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F),
                    new Vector3f(1.0F, 1.0F, 1.0F),
                    new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F)
            ));
            display.setPersistent(false);
        });
        item.addPassenger(text);
        state.visual = item;
    }

    private List<Reward> getRewardPool() {
        String base = "lootbox-teleport.animation.pool";
        org.bukkit.configuration.ConfigurationSection section = plugin.getConfig().getConfigurationSection(base);
        List<Reward> pool = new java.util.ArrayList<>();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                String path = base + "." + key;
                String id = plugin.getConfig().getString(path + ".itemsadder-id", "").trim();
                if (id.isEmpty()) continue;
                String materialName = plugin.getConfig().getString(path + ".fallback-material", "PAPER");
                Material material = Material.matchMaterial(materialName);
                if (material == null) material = Material.PAPER;
                pool.add(new Reward(key, id,
                        plugin.getConfig().getString(path + ".display-name", key), material,
                        plugin.getConfig().getInt(path + ".fallback-model-data", 0),
                        plugin.getConfig().getBoolean(path + ".unbreakable", false)));
            }
        }
        if (!pool.isEmpty()) return pool;

        // Fallback for existing server configurations that have not yet received the new pool section.
        pool.add(new Reward("pumpkin-sword", "server:pumpkin_sword", "Pumpkin Sword", Material.NETHERITE_SWORD, 10001, true));
        pool.add(new Reward("pumpkin-pickaxe", "server:pumpkin_pickaxe", "Pumpkin Pickaxe", Material.NETHERITE_PICKAXE, 10000, true));
        pool.add(new Reward("spooky-spice", "server:spooky_spice_item", " Spooky Spice", Material.PAPER, 10048, false));
        pool.add(new Reward("pumpkin-shield", "server:pumpkin_shield", "Pumpkin Shield", Material.SHIELD, 10000, true));
        return pool;
    }

    private Location getDisplayLocation(int displayIndex) {
        String base = "lootbox-teleport.animation.display-locations.";
        int configuredCount = 0;
        org.bukkit.configuration.ConfigurationSection section = plugin.getConfig().getConfigurationSection(
                "lootbox-teleport.animation.display-locations");
        if (section != null) configuredCount = section.getKeys(false).size();
        if (configuredCount == 0) return null;
        java.util.List<String> keys = new java.util.ArrayList<>(section.getKeys(false));
        keys.sort(String::compareTo);
        String key = keys.get(Math.floorMod(displayIndex, keys.size()));
        String path = base + key;
        World world = Bukkit.getWorld(plugin.getConfig().getString(path + ".world", "structure"));
        if (world == null) return null;
        return new Location(world,
                plugin.getConfig().getDouble(path + ".x", -32.21D),
                plugin.getConfig().getDouble(path + ".y", -60.0D),
                plugin.getConfig().getDouble(path + ".z", 113.13D),
                (float) plugin.getConfig().getDouble(path + ".yaw", 0.0D),
                (float) plugin.getConfig().getDouble(path + ".pitch", 0.0D));
    }

    private ItemStack createRewardItem(Reward reward) {
        ItemStack stack = null;
        try {
            CustomStack customStack = CustomStack.getInstance(reward.itemsAdderId);
            if (customStack != null && customStack.getItemStack() != null) {
                stack = customStack.getItemStack().clone();
            }
        } catch (Throwable exception) {
            plugin.getLogger().fine("Lootbox : item ItemsAdder indisponible pour " + reward.key);
        }

        if (stack == null) {
            stack = new ItemStack(reward.fallbackMaterial);
            ItemMeta fallbackMeta = stack.getItemMeta();
            if (fallbackMeta != null) {
                if (reward.fallbackModelData > 0) fallbackMeta.setCustomModelData(reward.fallbackModelData);
                stack.setItemMeta(fallbackMeta);
            }
        }

        stack.setAmount(1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.WHITE + reward.displayName);
            meta.setLore(List.of(ChatColor.WHITE + "", ChatColor.GOLD + " 2026 ᴇxᴄʟᴜꜱɪᴠᴇ"));
            if (reward.key.equalsIgnoreCase("spooky-spice")) meta.setMaxStackSize(1);
            if (reward.unbreakable) meta.setUnbreakable(true);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private void removeVisual(AnimationState state) {
        if (state.visual == null) return;
        for (Entity passenger : state.visual.getPassengers()) passenger.remove();
        state.visual.remove();
        state.visual = null;
    }

    private Location getAnimationLocation() {
        String path = "lootbox-teleport.animation.";
        World world = Bukkit.getWorld(plugin.getConfig().getString(path + "world", "structure"));
        if (world == null) return null;
        return new Location(world,
                plugin.getConfig().getDouble(path + "x", -32.21D),
                plugin.getConfig().getDouble(path + "y", -60.0D),
                plugin.getConfig().getDouble(path + "z", 113.13D),
                (float) plugin.getConfig().getDouble(path + "yaw", 0.0D),
                (float) plugin.getConfig().getDouble(path + "pitch", 0.0D));
    }

    private void runConfiguredNpcAnimation(String animation) {
        String command = plugin.getConfig().getString(
                "lootbox-teleport.animation." + animation + "-command",
                "iaentity citizens 11 anim play " + animation).trim();
        if (command.isEmpty()) return;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
}

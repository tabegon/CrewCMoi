package fr.crewcmoi.halloween.managers;

import dev.lone.itemsadder.api.CustomStack;
import fr.crewcmoi.Main;
import fr.crewcmoi.economie.managers.EconomyManager;
import fr.crewcmoi.other.utils.ConfigGuiItem;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class HalloweenManager {
    private final Main plugin;
    private final EconomyManager economy;
    private final NamespacedKey tableKey;
    private final File dataFile;
    private final YamlConfiguration data;
    private final Set<String> tables = new HashSet<>();

    public HalloweenManager(Main plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;
        this.tableKey = new NamespacedKey(plugin, "halloween_table");
        this.dataFile = new File(plugin.getDataFolder(), "halloween.yml");
        if (!dataFile.exists()) {
            try { plugin.getDataFolder().mkdirs(); dataFile.createNewFile(); } catch (IOException e) { plugin.getLogger().warning("Impossible de créer halloween.yml"); }
        }
        this.data = YamlConfiguration.loadConfiguration(dataFile);
        tables.addAll(data.getStringList("tables"));
    }

    public Main getPlugin() { return plugin; }
    public EconomyManager getEconomy() { return economy; }

    public ItemStack createTableItem() {
        String configuredId = plugin.getConfig().getString("halloween.table.itemsadder-id", "").trim();
        if (configuredId.isEmpty()) {
            plugin.getLogger().warning("Halloween : aucun itemsadder-id n'est configuré pour la table maudite.");
            return null;
        }

        CustomStack custom = CustomStack.getInstance(configuredId);
        if (custom == null || custom.getItemStack() == null) {
            plugin.getLogger().warning("Halloween : item ItemsAdder introuvable pour la table maudite : " + configuredId);
            return null;
        }

        ItemStack item = custom.getItemStack().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String configuredName = plugin.getConfig().getString("halloween.table.item-name", "").trim();
            if (!configuredName.isEmpty()) {
                meta.setDisplayName(color(configuredName));
            }
            meta.getPersistentDataContainer().set(tableKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Retourne la configuration d'un produit du marchand Halloween.
     */
    public ConfigurationSection getShopSlotConfig(int page, int slot) {
        ConfigurationSection trades = plugin.getConfig().getConfigurationSection("halloween.shop.pages.page-" + page + ".trades");
        if (trades == null) return null;
        for (String key : trades.getKeys(false)) {
            ConfigurationSection trade = trades.getConfigurationSection(key);
            if (trade != null && trade.getInt("product-slot", -1) == slot) return trade;
        }
        return null;
    }

    public ConfigurationSection getShopSlotConfig(int slot) {
        return getShopSlotConfig(1, slot);
    }

    /**
     * Crée l'item configuré pour un slot du marchand.
     *
     * Si l'ID correspond à la table maudite principale, on conserve le
     * PersistentDataContainer utilisé pour reconnaître la table placée.
     */
    public ItemStack createShopItem(ConfigurationSection section) {
        if (section == null) return null;

        String configuredId = section.getString("itemsadder-id", "").trim();
        String tableId = plugin.getConfig().getString("halloween.table.itemsadder-id", "").trim();

        ItemStack item;
        if (!configuredId.isEmpty() && !tableId.isEmpty()
                && configuredId.equalsIgnoreCase(tableId)) {
            item = createTableItem();
        } else {
            item = ConfigGuiItem.fromSection(plugin, section, Material.PAPER);
        }

        if (item == null) return null;

        if (section.contains("display-name") || section.isList("lore")) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (section.contains("display-name")) {
                    meta.setDisplayName(color(section.getString("display-name", "")));
                }
                if (section.isList("lore")) {
                    List<String> lore = new ArrayList<>();
                    for (String line : section.getStringList("lore")) {
                        lore.add(color(line));
                    }
                    meta.setLore(lore);
                }
                item.setItemMeta(meta);
            }
        }

        return item;
    }

    /**
     * Retourne le coût en Candy Corn d'un produit : il correspond à la quantité
     * de l'Arrow Exchange située exactement deux slots avant le produit.
     */
    public int getCandyCornCost(int page, int productSlot) {
        ConfigurationSection trade = getShopSlotConfig(page, productSlot);
        return trade == null ? -1 : Math.max(0, trade.getInt("cost", 0));
    }

    public int getCandyCornCost(int productSlot) {
        return getCandyCornCost(1, productSlot);
    }

    /** Vérifie combien de Candy Corn ItemsAdder sont présents dans l'inventaire. */
    public int countCandyCorn(Player player) {
        int total = 0;
        String candyId = plugin.getConfig().getString("halloween.candy-corn-itemsadder-id", "server:candy_corn").trim();
        if (candyId.isEmpty()) return 0;

        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack == null || stack.getType().isAir()) continue;
            CustomStack custom = CustomStack.byItemStack(stack);
            if (custom != null && candyId.equalsIgnoreCase(custom.getNamespacedID())) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    /** Retire exactement amount de Candy Corn. À appeler uniquement après validation de l'achat. */
    public boolean removeCandyCorn(Player player, int amount) {
        if (amount <= 0) return true;
        String candyId = plugin.getConfig().getString("halloween.candy-corn-itemsadder-id", "server:candy_corn").trim();
        if (candyId.isEmpty() || countCandyCorn(player) < amount) return false;

        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType().isAir()) continue;
            CustomStack custom = CustomStack.byItemStack(stack);
            if (custom == null || !candyId.equalsIgnoreCase(custom.getNamespacedID())) continue;

            int take = Math.min(remaining, stack.getAmount());
            int left = stack.getAmount() - take;
            if (left <= 0) player.getInventory().setItem(i, null);
            else {
                stack.setAmount(left);
                player.getInventory().setItem(i, stack);
            }
            remaining -= take;
        }
        return remaining == 0;
    }

    public double getShopPrice(ConfigurationSection section) {
        if (section == null) return -1.0;
        return section.getDouble("price", -1.0);
    }

    public boolean isTableItem(ItemStack item) {
        if (item == null || item.getType().isAir()) return false;

        String configuredId = plugin.getConfig().getString("halloween.table.itemsadder-id", "").trim();
        if (!configuredId.isEmpty()) {
            CustomStack custom = CustomStack.byItemStack(item);
            if (custom != null && configuredId.equalsIgnoreCase(custom.getNamespacedID())) return true;
        }

        if (!item.hasItemMeta()) return false;
        Byte value = item.getItemMeta().getPersistentDataContainer().get(tableKey, PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    public String locationKey(Location l) {
        return l.getWorld().getName() + ":" + l.getBlockX() + ":" + l.getBlockY() + ":" + l.getBlockZ();
    }
    public boolean isSpecialTable(Location l) { return tables.contains(locationKey(l)); }
    public void registerTable(Location l) { tables.add(locationKey(l)); save(); }
    public void unregisterTable(Location l) { tables.remove(locationKey(l)); save(); }

    public List<String> getChallengeIds() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("halloween.challenges");
        if (section == null) return List.of();
        List<String> ids = new ArrayList<>();
        for (String id : section.getKeys(false)) {
            ConfigurationSection challenge = section.getConfigurationSection(id);
            if (challenge != null && challenge.getBoolean("random-pool", false)) ids.add(id);
        }
        if (ids.isEmpty()) ids.addAll(section.getKeys(false));
        return ids;
    }

    public boolean hasChosenToday(UUID uuid) {
        String path = "players." + uuid;
        return LocalDate.now().toString().equals(data.getString(path + ".date"));
    }
    public String getChosenChallenge(UUID uuid) {
        if (!hasChosenToday(uuid)) return null;
        return data.getString("players." + uuid + ".challenge");
    }
    public int getProgress(UUID uuid) { return data.getInt("players." + uuid + ".progress", 0); }
    public int getGoal(UUID uuid) { return Math.max(1, data.getInt("players." + uuid + ".goal", 1)); }

    public boolean chooseRandomChallenge(Player player) {
        List<String> ids = getChallengeIds();
        if (ids.isEmpty()) return false;
        String selected = ids.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(ids.size()));
        return chooseChallenge(player, selected);
    }

    public boolean chooseChallenge(Player player, String id) {
        if (hasChosenToday(player.getUniqueId())) return false;
        ConfigurationSection challenge = plugin.getConfig().getConfigurationSection("halloween.challenges." + id);
        if (challenge == null) return false;
        String path = "players." + player.getUniqueId();
        int min = Math.max(1, challenge.getInt("min-amount", challenge.getInt("amount", 1)));
        int max = Math.max(min, challenge.getInt("max-amount", challenge.getInt("amount", min)));
        int goal = java.util.concurrent.ThreadLocalRandom.current().nextInt(min, max + 1);
        data.set(path + ".date", LocalDate.now().toString());
        data.set(path + ".challenge", id);
        data.set(path + ".progress", 0);
        data.set(path + ".goal", goal);
        data.set(path + ".completed", false);
        save();
        player.sendMessage(color(plugin.getConfig().getString("halloween.messages.challenge-selected", "&5Défi accepté : &f%challenge%&5 !")
                .replace("%challenge%", getChallengeName(id)).replace("%amount%", String.valueOf(goal))));
        player.sendMessage(color("&dObjectif révélé : &f" + getChallengeDescription(challenge, goal)));
        return true;
    }

    public boolean isCompleted(UUID uuid) { return hasChosenToday(uuid) && data.getBoolean("players." + uuid + ".completed", false); }

    public void handleKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;
        ConfigurationSection c = activeChallenge(player);
        if (c == null) return;
        String type = c.getString("type", "KILL").toUpperCase(Locale.ROOT);
        if (type.equals("KILL_PLAYER")) return;
        if (type.equals("MYTHIC_KILL")) {
            if (!isMythicMob(event.getEntity(), c.getString("target", ""))) return;
            addProgress(player, c, 1);
            return;
        }
        if (!type.equals("KILL")) return;
        if (event.getEntity() instanceof Player) return;
        String target = c.getString("target", "ANY");
        if (target.equalsIgnoreCase("ANY")) {
            if (!(event.getEntity() instanceof org.bukkit.entity.Monster)) return;
        } else if (!event.getEntityType().name().equalsIgnoreCase(target)) {
            return;
        }
        addProgress(player, c, 1);
    }

    public void handlePlayerKill(org.bukkit.event.entity.PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;
        ConfigurationSection c = activeChallenge(killer);
        if (c != null && c.getString("type", "").equalsIgnoreCase("KILL_PLAYER")) {
            addProgress(killer, c, 1);
        }
    }

    public void handlePickup(org.bukkit.event.entity.EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ConfigurationSection c = activeChallenge(player);
        if (c == null || !c.getString("type", "").equalsIgnoreCase("COLLECT_ITEMSADDER")) return;
        String targetId = c.getString("itemsadder-id", "").trim();
        if (targetId.isEmpty()) return;
        CustomStack picked = CustomStack.byItemStack(event.getItem().getItemStack());
        if (picked == null || !targetId.equalsIgnoreCase(picked.getNamespacedID())) return;
        addProgress(player, c, event.getItem().getItemStack().getAmount());
    }

    public void handleBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ConfigurationSection c = activeChallenge(player);
        if (c == null || !c.getString("type", "KILL").equalsIgnoreCase("BREAK")) return;
        String target = c.getString("target", "ANY");
        if (!target.equalsIgnoreCase("ANY") && !event.getBlock().getType().name().equalsIgnoreCase(target)) return;
        addProgress(player, c, 1);
    }

    private boolean isMythicMob(org.bukkit.entity.Entity entity, String target) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled("MythicMobs")) return false;
        try {
            Class<?> mythicBukkit = Class.forName("io.lumine.mythic.bukkit.MythicBukkit");
            Object instance = mythicBukkit.getMethod("inst").invoke(null);
            Object mobManager = instance.getClass().getMethod("getMobManager").invoke(instance);
            Object activeMob = mobManager.getClass().getMethod("getMythicMobInstance", org.bukkit.entity.Entity.class)
                    .invoke(mobManager, entity);
            if (activeMob == null) return false;
            Object mobType = activeMob.getClass().getMethod("getType").invoke(activeMob);
            Object internalName = mobType.getClass().getMethod("getInternalName").invoke(mobType);
            return target.isBlank() || target.equalsIgnoreCase(String.valueOf(internalName));
        } catch (ReflectiveOperationException | RuntimeException exception) {
            plugin.getLogger().fine("Impossible de vérifier le MythicMob pour un défi Halloween : " + exception.getMessage());
            return false;
        }
    }

    private ConfigurationSection activeChallenge(Player p) {
        String id = getChosenChallenge(p.getUniqueId());
        if (id == null || isCompleted(p.getUniqueId())) return null;
        return plugin.getConfig().getConfigurationSection("halloween.challenges." + id);
    }

    private void addProgress(Player p, ConfigurationSection c, int increment) {
        UUID uuid = p.getUniqueId();
        int goal = getGoal(uuid);
        int current = Math.min(goal, getProgress(uuid) + Math.max(1, increment));
        data.set("players." + uuid + ".progress", current);
        if (current >= goal) {
            data.set("players." + uuid + ".completed", true);
            giveRandomReward(p, c);
            p.sendMessage(color(plugin.getConfig().getString("halloween.messages.challenge-completed", "&aDéfi terminé ! Votre récompense vous a été donnée.")
                    .replace("%challenge%", getChallengeName(getChosenChallenge(uuid)))));
        }
        save();
    }

    public String getChallengeName(String id) {
        return color(plugin.getConfig().getString("halloween.challenges." + id + ".name", id));
    }

    private String getChallengeDescription(ConfigurationSection challenge, int goal) {
        String type = challenge.getString("type", "KILL").toUpperCase(Locale.ROOT);
        String target = challenge.getString("target", "").trim();
        return switch (type) {
            case "MYTHIC_KILL" -> "tuer " + goal + " MythicMobs" + (target.isEmpty() ? "" : " de type " + target);
            case "KILL" -> "tuer " + goal + (target.isEmpty() || target.equalsIgnoreCase("ANY")
                    ? " monstres hostiles" : " " + target);
            case "COLLECT_ITEMSADDER" -> "récupérer " + goal + " objets " + challenge.getString("itemsadder-id", "ItemsAdder");
            case "KILL_PLAYER" -> "tuer " + goal + (goal == 1 ? " joueur" : " joueurs");
            case "BREAK" -> "casser " + goal + " blocs" + (target.isEmpty() || target.equalsIgnoreCase("ANY") ? "" : " de type " + target);
            default -> "atteindre l'objectif : " + goal;
        };
    }

    private void giveRandomReward(Player p, ConfigurationSection challenge) {
        ConfigurationSection pool = plugin.getConfig().getConfigurationSection("halloween.reward-pool");
        if (pool != null && !pool.getKeys(false).isEmpty()) {
            List<String> rewardIds = new ArrayList<>(pool.getKeys(false));
            String id = rewardIds.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(rewardIds.size()));
            giveReward(p, pool.getConfigurationSection(id));
        } else {
            giveReward(p, challenge.getConfigurationSection("reward"));
        }
    }

    private void giveReward(Player p, ConfigurationSection reward) {
        if (reward == null) return;
        if (reward.contains("money")) {
            double amount = reward.getDouble("money");
            if (amount > 0) economy.deposit(p.getUniqueId(), amount);
            else if (amount < 0) economy.withdraw(p.getUniqueId(), -amount);
        }
        for (String command : reward.getStringList("commands")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("%player%", p.getName()));
        }
        if (reward.isConfigurationSection("items")) {
            for (String key : reward.getConfigurationSection("items").getKeys(false)) {
                Material mat = Material.matchMaterial(key);
                if (mat == null) continue;
                int amount = Math.max(1, reward.getInt("items." + key, 1));
                p.getInventory().addItem(new ItemStack(mat, amount));
            }
        }
        if (reward.isConfigurationSection("itemsadder")) {
            for (String id : reward.getConfigurationSection("itemsadder").getKeys(false)) {
                CustomStack custom = CustomStack.getInstance(id);
                if (custom == null || custom.getItemStack() == null) continue;
                ItemStack stack = custom.getItemStack().clone();
                stack.setAmount(Math.max(1, reward.getInt("itemsadder." + id, 1)));
                p.getInventory().addItem(stack);
            }
        }
        if (reward.isConfigurationSection("potion-items")) {
            for (String key : reward.getConfigurationSection("potion-items").getKeys(false)) {
                ConfigurationSection potion = reward.getConfigurationSection("potion-items." + key);
                if (potion == null) continue;
                org.bukkit.potion.PotionEffectType effect = org.bukkit.potion.PotionEffectType.getByName(key.toUpperCase(Locale.ROOT));
                if (effect == null) continue;
                int level = Math.max(1, potion.getInt("level", 1));
                int duration = Math.max(1, potion.getInt("duration-seconds", 60));
                int amount = Math.max(1, potion.getInt("amount", 1));
                ItemStack potionItem = new ItemStack(Material.POTION, amount);
                ItemMeta potionMeta = potionItem.getItemMeta();
                if (potionMeta instanceof org.bukkit.inventory.meta.PotionMeta meta) {
                    meta.addCustomEffect(new org.bukkit.potion.PotionEffect(effect, duration * 20, level - 1), true);
                    String displayName = potion.getString("display-name", "&dPotion de " + key + " " + romanLevel(level));
                    meta.setDisplayName(color(displayName));
                    potionItem.setItemMeta(meta);
                    p.getInventory().addItem(potionItem);
                }
            }
        }
        if (reward.isConfigurationSection("potions")) {
            for (String key : reward.getConfigurationSection("potions").getKeys(false)) {
                ConfigurationSection potion = reward.getConfigurationSection("potions." + key);
                if (potion == null) continue;
                org.bukkit.potion.PotionEffectType effect = org.bukkit.potion.PotionEffectType.getByName(key.toUpperCase(Locale.ROOT));
                if (effect == null) continue;
                int level = Math.max(1, potion.getInt("level", 1));
                int duration = Math.max(1, potion.getInt("duration-seconds", 60));
                p.addPotionEffect(new org.bukkit.potion.PotionEffect(effect, duration * 20, level - 1,
                        potion.getBoolean("ambient", false), potion.getBoolean("particles", true),
                        potion.getBoolean("icon", true)));
            }
        }
        String message = reward.getString("message");
        if (message != null && !message.isBlank()) p.sendMessage(color(message));
    }

    private String romanLevel(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(level);
        };
    }

    private void save() {
        data.set("tables", new ArrayList<>(tables));
        try { data.save(dataFile); } catch (IOException e) { plugin.getLogger().warning("Impossible de sauvegarder halloween.yml"); }
    }

    public String formatProgress(Player p) {
        String id = getChosenChallenge(p.getUniqueId());
        if (id == null) return "Aucun défi choisi aujourd'hui";
        ConfigurationSection c = plugin.getConfig().getConfigurationSection("halloween.challenges." + id);
        return getProgress(p.getUniqueId()) + "/" + (c == null ? 0 : getGoal(p.getUniqueId()));
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s); }
}

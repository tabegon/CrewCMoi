package fr.crewcmoi.wiki;

import fr.crewcmoi.Main;
import fr.crewcmoi.other.utils.GuiItems;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class WikiManager implements Listener {
    private final Main plugin;
    private final File seenFile;
    private final YamlConfiguration seenData;
    private final List<Topic> topics = List.of(
            new Topic("regles", "Règles du serveur", Material.WRITABLE_BOOK,
                    List.of("&cRespecte les joueurs et le staff.", "&cPas de triche, exploit, spam ou harcèlement.",
                            "&7Les sanctions peuvent aller du mute au bannissement.",
                            "&7Si une règle est ambiguë, demande une clarification au staff.",
                            "", "&eGuide complet : &f/wiki")),
            new Topic("pvp", "PvP et groupes", Material.IRON_SWORD,
                    List.of("&7Le PvP est actif dans les zones prévues.",
                            "&7Le groupe PvP de la cible détermine la réduction des dégâts liés au malus de l'attaquant.",
                            "&7Les groupes et malus sont définis par les règles du serveur.",
                            "", "&eCommandes : &f/bounty, /duel, /duelaccept, /spectate <joueur|stop>")),
            new Topic("primes", "Primes", Material.GOLD_INGOT,
                    List.of("&7Les primes permettent de récompenser l'élimination d'une cible.",
                            "&7Les règles de prime peuvent entraîner des malus PvP.",
                            "", "&eCommandes : &f/bounty, /bounty add <joueur> <montant> [raison]")),
            new Topic("duels", "Duels et arènes", Material.DIAMOND_SWORD,
                    List.of("&7Défie un joueur et accepte les défis reçus.",
                            "&7Les kits et les mises dépendent de la configuration du duel.",
                            "", "&eCommandes : &f/duel <joueur>, /duelaccept [deny], /spectate <joueur|stop>")),
            new Topic("claims", "Claims", Material.GRASS_BLOCK,
                    List.of("&7Protège ton terrain avec un claim.", "&7Ajoute des joueurs de confiance et configure les permissions.",
                            "&7Certains objets sont protégés contre le vol dans les coffres des claims.",
                            "", "&eCommandes : &f/claim, /claims, /unclaim",
                            "&eSous-commandes : &f/claim trust <joueur>, /claim untrust <joueur>, /claim info",
                            "&f/claim settings, /claim see, /claim shop, /claim buy, /claim sell <prix>, /claim ah")),
            new Topic("economie", "Économie et commandes", Material.EMERALD,
                    List.of("&eSolde : &f/bal, /balance, /baltop",
                            "&eConvertir de l'argent : &f/moneybag <montant>",
                            "&eTransférer : &f/pay <joueur> <montant>",
                            "&eVendre : &f/sell",
                            "&eHôtel des ventes : &f/ah, /ah sell <prix>",
                            "&eBoutiques : &f/shop",
                            "&eHomes : &f/home, /sethome, /delhome <home>",
                            "&eTéléportations : &f/spawn, /tpa <joueur>, /tpahere <joueur>, /tpaccept",
                            "&f/tpacceptall, /tpacceptteam",
                            "&7Les montants des paiements et ventes doivent être entiers.")),
            new Topic("mobs", "Mobs personnalisés", Material.SPAWNER,
                    List.of("&7Le serveur ajoute des créatures spéciales et des variantes saisonnières.",
                            "&7Leurs apparitions, compétences et récompenses varient selon la zone.",
                            "&7Observe leurs comportements et consulte les annonces du serveur.")),
            new Topic("items", "Items personnalisés", Material.NETHER_STAR,
                    List.of("&7Les items personnalisés peuvent avoir des modèles, recettes et capacités uniques.",
                            "&7Certains sont disponibles pendant des événements ou via des quêtes.",
                            "&7Les identifiants ItemsAdder commencent par server: dans la configuration.")),
            new Topic("teams", "Teams", Material.PLAYER_HEAD,
                    List.of("&7Crée une équipe, invite des joueurs et gère les demandes.",
                            "&7Le tir allié dépend des réglages de l'équipe.",
                            "", "&eCommandes : &f/team create <nom>, /team add <joueur>",
                            "&f/team accept, /team deny, /team leave, /team disband, /team info")),
            new Topic("quetes", "Quêtes et succès", Material.BOOK,
                    List.of("&7Les quêtes guident la découverte du serveur et peuvent débloquer des récompenses.",
                            "&7Les quêtes saisonnières peuvent changer au fil des événements.",
                            "&7Les quêtes disponibles sont présentées par les PNJ dédiés.",
                            "", "&eCommandes : &f/wiki")),
            new Topic("pets", "Pets et cosmétiques", Material.BONE,
                    List.of("&7Débloque des pets et des cosmétiques en jouant.",
                            "&7Certains pets ont un délai de retrait après invocation.",
                            "", "&eCommande : &f/pets")),
            new Topic("teleport", "Téléportation et homes", Material.ENDER_PEARL,
                    List.of("&7Utilise les demandes de téléportation et tes homes.",
                            "&7Les téléportations peuvent être bloquées pendant un combat.",
                            "", "&eCommandes : &f/spawn, /home, /sethome, /delhome <home>",
                            "&f/tpa <joueur>, /tpahere <joueur>, /tpaccept, /tpacceptall, /tpacceptteam"))
    );

    public WikiManager(Main plugin) {
        this.plugin = plugin;
        this.seenFile = new File(plugin.getDataFolder(), "wiki.yml");
        this.seenData = YamlConfiguration.loadConfiguration(seenFile);
    }

    public void open(Player player) {
        WikiHolder holder = new WikiHolder(null);
        Inventory inventory = Bukkit.createInventory(holder, 54, color("&8&lWiki &8• &7CrewCMoi"));
        holder.inventory = inventory;
        fill(inventory);
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 28, 29, 30, 31, 32};
        for (int i = 0; i < topics.size(); i++) {
            Topic topic = topics.get(i);
            inventory.setItem(slots[i], create(topic.material, "&e" + topic.title,
                    List.of("&7Consulter les informations", "", "&eCliquer pour ouvrir")));
        }
        inventory.setItem(49, create(Material.BARRIER, "&cFermer", List.of()));
        player.openInventory(inventory);
    }

    private void openTopic(Player player, Topic topic) {
        WikiHolder holder = new WikiHolder(topic.id);
        Inventory inventory = Bukkit.createInventory(holder, 54, color("&8Wiki &8• &7" + topic.title));
        holder.inventory = inventory;
        fill(inventory);
        List<String> lore = new ArrayList<>(topic.lines);
        lore.add("");
        lore.add("&7Utilise les commandes indiquées dans cette page.");
        inventory.setItem(22, create(topic.material, "&e" + topic.title, lore));
        inventory.setItem(49, create(Material.ARROW, "&eRetour au wiki", List.of("&7Revenir aux catégories")));
        inventory.setItem(53, create(Material.BARRIER, "&cFermer", List.of()));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onFirstJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String path = "seen." + player.getUniqueId();
        if (seenData.getBoolean(path, false)) return;
        seenData.set(path, true);
        try {
            plugin.getDataFolder().mkdirs();
            seenData.save(seenFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("Impossible d'enregistrer le premier affichage du wiki : " + exception.getMessage());
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) open(player);
        }, 40L);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof WikiHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getInventory().getSize()) return;
        if (slot == 53) {
            player.closeInventory();
            return;
        }
        if (holder.topicId != null) {
            if (slot == 49) open(player);
            return;
        }
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 28, 29, 30, 31, 32};
        for (int i = 0; i < Math.min(slots.length, topics.size()); i++) {
            if (slot == slots[i]) {
                openTopic(player, topics.get(i));
                return;
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof WikiHolder) event.setCancelled(true);
    }

    public void registerAdvancementTab() {
        String json = """
                {
                  "display": {
                    "icon": {"id": "minecraft:knowledge_book"},
                    "title": {"text": "Wiki CrewCMoi"},
                    "description": {"text": "Le guide du serveur. Utilise /wiki pour ouvrir le guide complet."},
                    "background": "minecraft:textures/gui/advancements/backgrounds/adventure.png",
                    "frame": "task",
                    "show_toast": false,
                    "announce_to_chat": false,
                    "hidden": false
                  },
                  "criteria": {
                    "wiki": {"trigger": "minecraft:impossible"}
                  }
                }
                """;
        try {
            Bukkit.getUnsafe().loadAdvancement(new NamespacedKey(plugin, "wiki/root"), json);
        } catch (Throwable exception) {
            plugin.getLogger().warning("Impossible d'ajouter l'onglet Wiki aux succès (L) : " + exception.getMessage());
        }
    }

    private void fill(Inventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) inventory.setItem(i, GuiItems.nothing(" "));
    }

    private ItemStack create(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            meta.setLore(lore.stream().map(this::color).toList());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    private record Topic(String id, String title, Material material, List<String> lines) {}

    private static final class WikiHolder implements InventoryHolder {
        private final String topicId;
        private Inventory inventory;
        private WikiHolder(String topicId) { this.topicId = topicId; }
        @Override public Inventory getInventory() { return inventory; }
    }
}

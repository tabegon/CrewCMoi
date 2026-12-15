package fr.crewcmoi.dtplugin.player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public final class GestionnaireDeTetes implements Listener {

    private static final int COEURS_PAR_TETE = 3;
    private static final double POINTS_PAR_COEUR = 2.0;
    private final File fichier;
    private final NamespacedKey cleVictime;
    private final NamespacedKey cleBonus;
    private final Map<UUID, Integer> coeurs = new HashMap<>();
    private final Set<UUID> tetesRecuperees = new HashSet<>();

    public GestionnaireDeTetes(Plugin plugin) {
        fichier = new File(plugin.getDataFolder(), "coeurs-tetes.yml");
        cleVictime = new NamespacedKey(plugin, "tete_victime");
        cleBonus = new NamespacedKey(plugin, "coeurs_tetes");
        charger();
    }

    @EventHandler
    public void quandUnJoueurSeConnecte(PlayerJoinEvent evenement) {
        appliquerLesCoeurs(evenement.getPlayer(), coeurs.getOrDefault(evenement.getPlayer().getUniqueId(), 0));
    }

    @EventHandler
    public void quandUnJoueurMeurt(PlayerDeathEvent evenement) {
        Player victime = evenement.getEntity();
        ItemStack tete = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) tete.getItemMeta();
        meta.setOwningPlayer(victime);
        meta.displayName(net.kyori.adventure.text.Component.text("Tête de " + victime.getName()));
        meta.getPersistentDataContainer().set(cleVictime, PersistentDataType.STRING, victime.getUniqueId().toString());
        tete.setItemMeta(meta);
        evenement.getDrops().add(tete);
    }

    @EventHandler
    public void quandUneTeteEstRecuperee(EntityPickupItemEvent evenement) {
        if (!(evenement.getEntity() instanceof Player joueur)) return;
        ItemStack item = evenement.getItem().getItemStack();
        if (item.getType() != Material.PLAYER_HEAD || !item.hasItemMeta()) return;
        String valeur = item.getItemMeta().getPersistentDataContainer().get(cleVictime, PersistentDataType.STRING);
        if (valeur == null) return;
        UUID victime;
        try { victime = UUID.fromString(valeur); }
        catch (IllegalArgumentException exception) { return; }
        evenement.setCancelled(true);
        evenement.getItem().remove();
        if (!tetesRecuperees.add(victime)) {
            joueur.sendMessage("§cCette tête a déjà été récupérée.");
            return;
        }
        int total = coeurs.merge(joueur.getUniqueId(), COEURS_PAR_TETE, Integer::sum);
        appliquerLesCoeurs(joueur, total);
        sauvegarder();
        joueur.sendMessage("§aVous gagnez 3 cœurs permanents grâce à cette tête. Total : " + total + ".");
    }

    private void appliquerLesCoeurs(Player joueur, int nombre) {
        AttributeInstance attribut = joueur.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (attribut == null) return;
        attribut.getModifiers().stream().filter(modificateur -> modificateur.getKey().equals(cleBonus))
                .toList().forEach(attribut::removeModifier);
        if (nombre > 0) {
            attribut.addTransientModifier(new AttributeModifier(cleBonus, nombre * POINTS_PAR_COEUR,
                    AttributeModifier.Operation.ADD_NUMBER));
        }
        if (joueur.getHealth() > attribut.getValue()) joueur.setHealth(attribut.getValue());
    }

    private void charger() {
        if (!fichier.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(fichier);
        for (String cle : config.getConfigurationSection("joueurs") == null
                ? Set.<String>of() : config.getConfigurationSection("joueurs").getKeys(false)) {
            try { coeurs.put(UUID.fromString(cle), config.getInt("joueurs." + cle)); }
            catch (IllegalArgumentException ignore) { }
        }
        for (String valeur : config.getStringList("tetes-recuperes")) {
            try { tetesRecuperees.add(UUID.fromString(valeur)); }
            catch (IllegalArgumentException ignore) { }
        }
    }

    private void sauvegarder() {
        YamlConfiguration config = new YamlConfiguration();
        coeurs.forEach((joueur, total) -> config.set("joueurs." + joueur, total));
        config.set("tetes-recuperes", tetesRecuperees.stream().map(UUID::toString).toList());
        try { config.save(fichier); }
        catch (IOException exception) { throw new IllegalStateException("Sauvegarde des cœurs de têtes impossible", exception); }
    }
}

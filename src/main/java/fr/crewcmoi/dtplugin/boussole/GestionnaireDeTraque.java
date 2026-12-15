package fr.crewcmoi.dtplugin.boussole;

import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class GestionnaireDeTraque implements Listener {

    private static final long DUREE_EN_MILLIS = 30L * 60L * 1000L;
    private final Plugin plugin;
    private final ArmesDuJoueur armes;
    private final GestionnaireDeConfiance confiance;
    private final NamespacedKey cleTraqueur;
    private final NamespacedKey cleExpiration;
    private final NamespacedKey cleCible;
    private final NamespacedKey cleRecette;

    public GestionnaireDeTraque(Plugin plugin, ArmesDuJoueur armes, GestionnaireDeConfiance confiance) {
        this.plugin = plugin;
        this.armes = armes;
        this.confiance = confiance;
        cleTraqueur = new NamespacedKey(plugin, "tracker");
        cleExpiration = new NamespacedKey(plugin, "tracker_expiration");
        cleCible = new NamespacedKey(plugin, "tracker_cible");
        cleRecette = new NamespacedKey(plugin, "tracker_recette");
    }

    public void demarrer() {
        ItemStack resultat = new ItemStack(Material.COMPASS);
        var meta = resultat.getItemMeta();
        meta.displayName(net.kyori.adventure.text.Component.text("Boussole de traque"));
        meta.getPersistentDataContainer().set(cleTraqueur, PersistentDataType.BYTE, (byte) 1);
        resultat.setItemMeta(meta);
        ShapedRecipe recette = new ShapedRecipe(cleRecette, resultat);
        recette.shape("IEI", "RCR", "IGI");
        recette.setIngredient('I', Material.IRON_INGOT);
        recette.setIngredient('E', Material.ENDER_EYE);
        recette.setIngredient('R', Material.REDSTONE);
        recette.setIngredient('C', Material.COMPASS);
        recette.setIngredient('G', Material.GOLD_INGOT);
        Bukkit.addRecipe(recette);
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, this::actualiser, 20L, 20L);
    }

    public void arreter() { Bukkit.removeRecipe(cleRecette); }

    @EventHandler
    public void quandLaBoussoleEstFabriquee(CraftItemEvent evenement) {
        ItemStack resultat = evenement.getRecipe().getResult();
        if (!estUnTracker(resultat)) return;
        ItemStack copie = resultat.clone();
        var meta = copie.getItemMeta();
        meta.getPersistentDataContainer().set(cleExpiration, PersistentDataType.LONG,
                System.currentTimeMillis() + DUREE_EN_MILLIS);
        copie.setItemMeta(meta);
        evenement.getInventory().setResult(copie);
    }

    private void actualiser() {
        long maintenant = System.currentTimeMillis();
        for (Player traqueur : Bukkit.getOnlinePlayers()) {
            for (ItemStack item : traqueur.getInventory().getContents()) {
                if (!estUnTracker(item)) continue;
                var meta = item.getItemMeta();
                Long expiration = meta.getPersistentDataContainer().get(cleExpiration, PersistentDataType.LONG);
                if (expiration == null) {
                    meta.getPersistentDataContainer().set(cleExpiration, PersistentDataType.LONG, maintenant + DUREE_EN_MILLIS);
                    item.setItemMeta(meta);
                    expiration = maintenant + DUREE_EN_MILLIS;
                }
                if (expiration <= maintenant) {
                    item.setType(Material.AIR);
                    traqueur.sendActionBar(net.kyori.adventure.text.Component.text("§cVotre boussole de traque est expirée."));
                    continue;
                }
                Player cible = trouverLaCible(traqueur);
                if (cible == null) {
                    String ancienneCible = meta.getPersistentDataContainer().get(cleCible, PersistentDataType.STRING);
                    item.setItemMeta(meta);
                    String temps = (expiration - maintenant) / 60000 + "m";
                    if (ancienneCible != null) {
                        try {
                            UUID identifiant = UUID.fromString(ancienneCible);
                            var joueurHorsLigne = Bukkit.getOfflinePlayer(identifiant);
                            String nom = joueurHorsLigne.getName() == null ? ancienneCible : joueurHorsLigne.getName();
                            String statut = joueurHorsLigne.isOnline() ? "hors de votre dimension" : "hors ligne";
                            traqueur.sendActionBar(net.kyori.adventure.text.Component.text("§6Cible : §f" + nom
                                    + " §8| §c" + statut + " §8| §6Temps : §f" + temps));
                        } catch (IllegalArgumentException exception) {
                            traqueur.sendActionBar(net.kyori.adventure.text.Component.text("§7Aucune cible armée. Temps : " + temps));
                        }
                    } else {
                        traqueur.sendActionBar(net.kyori.adventure.text.Component.text("§7Aucune cible armée dans votre dimension. Temps : " + temps));
                    }
                    continue;
                }
                meta.getPersistentDataContainer().set(cleCible, PersistentDataType.STRING, cible.getUniqueId().toString());
                if (meta instanceof CompassMeta boussole) {
                    boussole.setLodestone(cible.getLocation().getBlock().getLocation());
                    boussole.setLodestoneTracked(false);
                }
                item.setItemMeta(meta);
                long secondes = Math.max(0L, (expiration - maintenant + 999L) / 1000L);
                long distance = Math.round(traqueur.getLocation().distance(cible.getLocation()));
                traqueur.sendActionBar(net.kyori.adventure.text.Component.text("§6Cible : §f" + cible.getName()
                        + " §8| §6Distance : §f" + distance + "m §8| §6Temps : §f" + (secondes / 60) + "m " + (secondes % 60) + "s"));
            }
        }
    }

    private Player trouverLaCible(Player traqueur) {
        return Bukkit.getOnlinePlayers().stream()
                .filter(joueur -> !joueur.equals(traqueur) && joueur.getWorld().equals(traqueur.getWorld()))
                .filter(joueur -> !confiance.estTrusted(traqueur, joueur))
                .filter(joueur -> !armes.armesPossedees(joueur).isEmpty())
                .min(Comparator.comparingDouble(joueur -> joueur.getLocation().distanceSquared(traqueur.getLocation())))
                .orElse(null);
    }

    private boolean estUnTracker(ItemStack item) {
        return item != null && item.getType() == Material.COMPASS && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(cleTraqueur, PersistentDataType.BYTE);
    }
}

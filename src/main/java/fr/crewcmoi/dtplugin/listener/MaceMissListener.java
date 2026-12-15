package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;
import org.bukkit.plugin.Plugin;

public final class MaceMissListener implements Listener {

    private static final String IDENTIFIANT = "coup_ecrasant";
    private static final double CHUTE_MINIMALE = 1.5;
    private final Map<java.util.UUID, Long> impactsRecents = new ConcurrentHashMap<>();
    private final Plugin plugin;
    private final ConfigurationCourante configuration;
    private final ArmesDuJoueur armes;
    private final GestionnaireDeCooldown cooldowns;
    private final NotificateurDeCooldown notificateur;
    private final GestionnaireDeMessages messages;
    private final AffichageDuCooldown affichage;

    public MaceMissListener(Plugin plugin, ConfigurationCourante configuration, ArmesDuJoueur armes,
                            GestionnaireDeCooldown cooldowns, NotificateurDeCooldown notificateur,
                            GestionnaireDeMessages messages, AffichageDuCooldown affichage) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.armes = armes;
        this.cooldowns = cooldowns;
        this.notificateur = notificateur;
        this.messages = messages;
        this.affichage = affichage;
    }

    @EventHandler
    public void quandUnJoueurFrappeDansLeVide(PlayerAnimationEvent evenement) {
        Player joueur = evenement.getPlayer();
        if (joueur.getFallDistance() <= CHUTE_MINIMALE
                || armes.armeEnMainPrincipale(joueur).map(arme -> arme.identifiant() != IdentifiantArme.MACE).orElse(true)) return;
        long instantDuSwing = System.nanoTime();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!joueur.isOnline() || joueur.getFallDistance() <= CHUTE_MINIMALE) return;
            if (impactsRecents.getOrDefault(joueur.getUniqueId(), 0L) >= instantDuSwing) return;
            Vector direction = joueur.getEyeLocation().getDirection();
            boolean touche = joueur.getWorld().rayTraceEntities(joueur.getEyeLocation(), direction, 4.0, 0.8,
                    entite -> entite instanceof LivingEntity && entite != joueur && entite.isValid()) != null;
            if (!touche) appliquerLeCooldown(joueur);
        }, 2L);
    }

    @EventHandler
    public void quandUnJoueurToucheUneEntiteAvecLaMace(EntityDamageByEntityEvent evenement) {
        if (evenement.getDamager() instanceof Player joueur && joueur.getFallDistance() > CHUTE_MINIMALE
                && armes.armeEnMainPrincipale(joueur).map(arme -> arme.identifiant() == IdentifiantArme.MACE).orElse(false)) {
            impactsRecents.put(joueur.getUniqueId(), System.nanoTime());
        }
    }

    private void appliquerLeCooldown(Player joueur) {
        if (!cooldowns.estDisponible(joueur.getUniqueId(), IDENTIFIANT)) {
            notificateur.notifier(joueur, IDENTIFIANT);
            return;
        }
        Duration duree = Duration.ofSeconds(configuration.parametresDesArmes().mace().cooldown());
        cooldowns.demarrer(joueur.getUniqueId(), IDENTIFIANT, duree);
        affichage.afficher(joueur, joueur.getInventory().getItemInMainHand(), duree.toSeconds());
        messages.envoyerDansLaBarreDAction(joueur, CleDeMessage.CAPACITE_ACTIVEE,
                Map.of("capacite", messages.nomDeCapacite(IDENTIFIANT)));
    }
}

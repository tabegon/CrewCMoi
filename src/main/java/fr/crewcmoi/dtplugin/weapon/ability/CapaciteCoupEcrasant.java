package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import java.time.Duration;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CapaciteCoupEcrasant implements CapaciteSurCoup {

    private static final float DISTANCE_DE_CHUTE_MINIMALE = 1.5f;

    private final ConfigurationCourante configuration;
    private final GestionnaireDeCooldown cooldowns;
    private final NotificateurDeCooldown notificateur;
    private final GestionnaireDeMessages messages;
    private final AffichageDuCooldown affichage;

    public CapaciteCoupEcrasant(ConfigurationCourante configuration, GestionnaireDeCooldown cooldowns,
                                NotificateurDeCooldown notificateur, GestionnaireDeMessages messages,
                                  AffichageDuCooldown affichage) {
        this.configuration = configuration;
        this.cooldowns = cooldowns;
        this.notificateur = notificateur;
        this.messages = messages;
        this.affichage = affichage;
    }

    @Override
    public String identifiant() {
        return "coup_ecrasant";
    }

    @Override
    public void apresUnCoup(EntityDamageByEntityEvent evenement, Player attaquant) {
        if (attaquant.getFallDistance() > DISTANCE_DE_CHUTE_MINIMALE) {
            if (cooldowns.estDisponible(attaquant.getUniqueId(), identifiant())) {
                autoriserLeCoupEcrasant(attaquant);
            } else {
                evenement.setCancelled(true);
                notificateur.notifier(attaquant, identifiant());
            }
        }
    }

    private void autoriserLeCoupEcrasant(Player attaquant) {
        Duration duree = Duration.ofSeconds(configuration.parametresDesArmes().mace().cooldown());
        cooldowns.demarrer(attaquant.getUniqueId(), identifiant(), duree);
        affichage.afficher(attaquant, attaquant.getInventory().getItemInMainHand(), duree.toSeconds());
        messages.envoyerDansLaBarreDAction(attaquant, CleDeMessage.CAPACITE_ACTIVEE,
                Map.of("capacite", messages.nomDeCapacite(identifiant())));
    }
}

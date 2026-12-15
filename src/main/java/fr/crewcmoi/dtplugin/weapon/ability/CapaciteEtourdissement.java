package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.ConversionsDeTemps;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.weapon.combat.GestionnaireDEtourdissement;
import java.time.Duration;
import java.util.Map;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CapaciteEtourdissement implements CapaciteSurCoup {

    private final ConfigurationCourante configuration;
    private final GestionnaireDeCooldown cooldowns;
    private final NotificateurDeCooldown notificateur;
    private final GestionnaireDeMessages messages;
    private final GestionnaireDEtourdissement etourdissements;
    private final AffichageDuCooldown affichage;

    public CapaciteEtourdissement(ConfigurationCourante configuration, GestionnaireDeCooldown cooldowns,
                                  NotificateurDeCooldown notificateur, GestionnaireDeMessages messages,
                                  GestionnaireDEtourdissement etourdissements,
                                  AffichageDuCooldown affichage) {
        this.configuration = configuration;
        this.cooldowns = cooldowns;
        this.notificateur = notificateur;
        this.messages = messages;
        this.etourdissements = etourdissements;
        this.affichage = affichage;
    }

    @Override
    public String identifiant() {
        return "etourdissement";
    }

    @Override
    public void apresUnCoup(EntityDamageByEntityEvent evenement, Player attaquant) {
        if (evenement.isCritical() && evenement.getEntity() instanceof LivingEntity cible) {
            if (cooldowns.estDisponible(attaquant.getUniqueId(), identifiant())) {
                etourdirLaCible(attaquant, cible);
            } else {
                notificateur.notifier(attaquant, identifiant());
            }
        }
    }

    private void etourdirLaCible(Player attaquant, LivingEntity cible) {
        ParametresArmes.BattleAxe parametres = configuration.parametresDesArmes().battleAxe();
        etourdissements.etourdir(cible, ConversionsDeTemps.secondesEnTicks(parametres.dureeDEtourdissementEnSecondes()));
        Duration dureeDuCooldown = Duration.ofSeconds(parametres.cooldown());
        cooldowns.demarrer(attaquant.getUniqueId(), identifiant(), dureeDuCooldown);
        affichage.afficher(attaquant, attaquant.getInventory().getItemInMainHand(), dureeDuCooldown.toSeconds());
        messages.envoyerDansLaBarreDAction(attaquant, CleDeMessage.CAPACITE_ACTIVEE,
                Map.of("capacite", messages.nomDeCapacite(identifiant())));
    }
}

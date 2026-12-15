package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import java.time.Duration;
import java.util.Map;
import org.bukkit.entity.Player;

public final class ActivateurDeCapacites {

    private final RegistreDesCapacites capacites;
    private final GestionnaireDeCooldown cooldowns;
    private final NotificateurDeCooldown notificateur;
    private final GestionnaireDeMessages messages;
    private final AffichageDuCooldown affichage;

    public ActivateurDeCapacites(RegistreDesCapacites capacites, GestionnaireDeCooldown cooldowns,
                                 NotificateurDeCooldown notificateur, GestionnaireDeMessages messages,
                                 AffichageDuCooldown affichage) {
        this.capacites = capacites;
        this.cooldowns = cooldowns;
        this.notificateur = notificateur;
        this.messages = messages;
        this.affichage = affichage;
    }

    public void activerLesCapacitesDuClic(Player joueur, ArmePossedee arme, TypeDeDeclencheur declencheur) {
        for (CapaciteActivable capacite : capacites.activablesDe(arme.identifiant())) {
            if (capacite.declencheur() == declencheur) {
                activerSiLeCooldownLePermet(joueur, arme, capacite);
            }
        }
    }

    private void activerSiLeCooldownLePermet(Player joueur, ArmePossedee arme, CapaciteActivable capacite) {
        if (cooldowns.estDisponible(joueur.getUniqueId(), capacite.identifiant())) {
            activerPuisDemarrerLeCooldown(joueur, arme, capacite);
        } else {
            notificateur.notifier(joueur, capacite.identifiant());
        }
    }

    private void activerPuisDemarrerLeCooldown(Player joueur, ArmePossedee arme, CapaciteActivable capacite) {
        if (capacite.activer(joueur)) {
            Duration duree = Duration.ofSeconds(capacite.dureeDuCooldownEnSecondes());
            cooldowns.demarrer(joueur.getUniqueId(), capacite.identifiant(), duree);
            montrerLeCooldownSurLItemSiCapaciteUnique(joueur, arme, duree);
            messages.envoyerDansLaBarreDAction(joueur, CleDeMessage.CAPACITE_ACTIVEE,
                    Map.of("capacite", messages.nomDeCapacite(capacite.identifiant())));
        }
    }

    private void montrerLeCooldownSurLItemSiCapaciteUnique(Player joueur, ArmePossedee arme, Duration duree) {
        if (capacites.activablesDe(arme.identifiant()).size() == 1) {
            affichage.afficher(joueur, arme.item(), duree.toSeconds());
        }
    }
}

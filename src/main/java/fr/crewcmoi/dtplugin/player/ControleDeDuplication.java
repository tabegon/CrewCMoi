package fr.crewcmoi.dtplugin.player;

import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.entity.Player;

public final class ControleDeDuplication {

    private final ArmesDuJoueur armesDuJoueur;
    private final RegistreDesCrafts registre;
    private final GestionnaireDeMessages messages;
    private final Logger journal;

    public ControleDeDuplication(ArmesDuJoueur armesDuJoueur, RegistreDesCrafts registre,
                                 GestionnaireDeMessages messages, Logger journal) {
        this.armesDuJoueur = armesDuJoueur;
        this.registre = registre;
        this.messages = messages;
        this.journal = journal;
    }

    public void supprimerLesDuplicatas(Collection<? extends Player> joueurs) {
        for (List<PossessionDeJoueur> exemplaires : regrouperParInstance(joueurs).values()) {
            if (exemplaires.size() > 1) {
                supprimerLesExemplairesEnTrop(exemplaires);
            }
        }
    }

    private Map<UUID, List<PossessionDeJoueur>> regrouperParInstance(Collection<? extends Player> joueurs) {
        Map<UUID, List<PossessionDeJoueur>> parInstance = new HashMap<>();
        for (Player joueur : joueurs) {
            for (ArmePossedee arme : armesDuJoueur.armesPossedees(joueur)) {
                parInstance.computeIfAbsent(arme.instance(), instance -> new ArrayList<>())
                        .add(new PossessionDeJoueur(joueur, arme));
            }
        }
        return parInstance;
    }

    private void supprimerLesExemplairesEnTrop(List<PossessionDeJoueur> exemplaires) {
        PossessionDeJoueur aConserver = choisirLExemplaireAConserver(exemplaires);
        for (PossessionDeJoueur exemplaire : exemplaires) {
            if (exemplaire != aConserver) {
                retirerLExemplaire(exemplaire);
            }
        }
    }

    private PossessionDeJoueur choisirLExemplaireAConserver(List<PossessionDeJoueur> exemplaires) {
        IdentifiantArme arme = exemplaires.get(0).arme().identifiant();
        Optional<UUID> detenteurEnregistre = registre.recupererDetenteur(arme);
        return exemplaires.stream()
                .filter(exemplaire -> detenteurEnregistre.isPresent()
                        && exemplaire.joueur().getUniqueId().equals(detenteurEnregistre.get()))
                .findFirst()
                .orElse(exemplaires.get(0));
    }

    private void retirerLExemplaire(PossessionDeJoueur exemplaire) {
        exemplaire.joueur().getInventory().setItem(exemplaire.arme().emplacement(), null);
        journal.warning("Duplication détectée et supprimée : " + exemplaire.arme().identifiant().cleTechnique()
                + " chez " + exemplaire.joueur().getName());
        messages.envoyer(exemplaire.joueur(), CleDeMessage.DUPLICATION_DETECTEE);
    }

    private record PossessionDeJoueur(Player joueur, ArmePossedee arme) {
    }
}

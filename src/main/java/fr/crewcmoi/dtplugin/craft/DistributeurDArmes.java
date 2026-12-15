package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.weapon.FabriqueDItemsDArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.entity.Player;

public final class DistributeurDArmes {

    private final ConfigurationCourante configuration;
    private final RegistreDesCrafts registre;
    private final FabriqueDItemsDArmes fabrique;
    private final Logger journal;

    public DistributeurDArmes(ConfigurationCourante configuration, RegistreDesCrafts registre,
                              FabriqueDItemsDArmes fabrique, Logger journal) {
        this.configuration = configuration;
        this.registre = registre;
        this.fabrique = fabrique;
        this.journal = journal;
    }

    public ResultatDeDistribution distribuer(IdentifiantArme arme, Player destinataire, String nomDeLAdministrateur) {
        if (registre.armeDejaFabriquee(arme)) {
            return ResultatDeDistribution.DEJA_FABRIQUEE;
        }
        if (destinataire.getInventory().firstEmpty() < 0) {
            return ResultatDeDistribution.INVENTAIRE_PLEIN;
        }
        return enregistrerPuisRemettre(arme, destinataire, nomDeLAdministrateur);
    }

    public ResultatDeDistribution distribuerForce(IdentifiantArme arme, Player destinataire, String nomDeLAdministrateur) {
        if (destinataire.getInventory().firstEmpty() < 0) {
            return ResultatDeDistribution.INVENTAIRE_PLEIN;
        }
        UUID instance = UUID.randomUUID();
        EnregistrementDeCraft fiche = new EnregistrementDeCraft(arme, instance, destinataire.getUniqueId(),
                destinataire.getName(), System.currentTimeMillis(), destinataire.getUniqueId());
        ResultatDeCraft resultat = registre.enregistrerLeCraft(fiche);
        if (resultat == ResultatDeCraft.ENREGISTRE) {
            remettreLArme(arme, instance, destinataire, nomDeLAdministrateur);
            return ResultatDeDistribution.DISTRIBUEE;
        }
        if (resultat == ResultatDeCraft.DEJA_FABRIQUEE) {
            remettreUneCopieSansRemplacerLeRegistre(arme, destinataire, nomDeLAdministrateur);
            return ResultatDeDistribution.DISTRIBUEE;
        }
        return ResultatDeDistribution.ERREUR_DE_SAUVEGARDE;
    }

    private void remettreUneCopieSansRemplacerLeRegistre(IdentifiantArme arme, Player destinataire, String administrateur) {
        destinataire.getInventory().addItem(fabrique.creerItemAdministrateur(configuration.arme(arme), UUID.randomUUID()));
        journal.warning("Don administrateur hors événement : " + arme.cleTechnique() + " donnée à "
                + destinataire.getName() + " par " + administrateur);
    }

    private ResultatDeDistribution enregistrerPuisRemettre(IdentifiantArme arme, Player destinataire,
                                                           String nomDeLAdministrateur) {
        UUID instance = UUID.randomUUID();
        EnregistrementDeCraft fiche = new EnregistrementDeCraft(arme, instance, destinataire.getUniqueId(),
                destinataire.getName(), System.currentTimeMillis(), destinataire.getUniqueId());
        ResultatDeCraft resultat = registre.enregistrerLeCraft(fiche);
        if (resultat == ResultatDeCraft.ENREGISTRE) {
            remettreLArme(arme, instance, destinataire, nomDeLAdministrateur);
            return ResultatDeDistribution.DISTRIBUEE;
        }
        if (resultat == ResultatDeCraft.DEJA_FABRIQUEE) {
            return ResultatDeDistribution.DEJA_FABRIQUEE;
        }
        return ResultatDeDistribution.ERREUR_DE_SAUVEGARDE;
    }

    private void remettreLArme(IdentifiantArme arme, UUID instance, Player destinataire, String nomDeLAdministrateur) {
        destinataire.getInventory().addItem(fabrique.creerItem(configuration.arme(arme), instance));
        journal.warning("Don administrateur : " + arme.cleTechnique() + " donnée à " + destinataire.getName()
                + " par " + nomDeLAdministrateur + " (compte comme le craft unique de l'arme)");
    }
}

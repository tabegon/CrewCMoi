package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.player.BonusDeVie;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.DonneesDesArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Optional;
import org.bukkit.entity.Player;

public final class CapaciteVolDeCoeur implements CapaciteSurElimination, CapaciteSynchronisee {

    private static final String CLE_DES_COEURS = "coeurs_supplementaires";

    private final ConfigurationCourante configuration;
    private final DonneesDesArmes donnees;
    private final BonusDeVie bonusDeVie;

    public CapaciteVolDeCoeur(ConfigurationCourante configuration, DonneesDesArmes donnees, BonusDeVie bonusDeVie) {
        this.configuration = configuration;
        this.donnees = donnees;
        this.bonusDeVie = bonusDeVie;
    }

    @Override
    public String identifiant() {
        return "vol_de_coeur";
    }

    @Override
    public void apresUneElimination(Player tueur, Player victime) {
        int nouveauxCoeurs = CalculsDeProgression.coeursApresUneElimination(lireLesCoeurs(), coeursMaximum());
        donnees.ecrireEntier(IdentifiantArme.LIFESTEAL_SWORD, CLE_DES_COEURS, nouveauxCoeurs);
        bonusDeVie.appliquer(tueur, nouveauxCoeurs);
        org.bukkit.attribute.AttributeInstance attributVie = tueur.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH);
        if (attributVie != null) {
            tueur.setHealth(Math.min(attributVie.getValue(), tueur.getHealth() + 2.0));
        }
    }

    @Override
    public void synchroniser(Player joueur, Optional<ArmePossedee> arme) {
        if (arme.isPresent()) {
            bonusDeVie.appliquer(joueur, Math.min(lireLesCoeurs(), coeursMaximum()));
        } else {
            bonusDeVie.retirer(joueur);
        }
    }

    private int lireLesCoeurs() {
        return donnees.lireEntier(IdentifiantArme.LIFESTEAL_SWORD, CLE_DES_COEURS, 0);
    }

    private int coeursMaximum() {
        return configuration.parametresDesArmes().lifestealSword().coeursSupplementairesMaximum();
    }
}

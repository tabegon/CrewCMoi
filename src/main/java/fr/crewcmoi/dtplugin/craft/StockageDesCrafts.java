package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.List;
import java.util.UUID;

public interface StockageDesCrafts {

    List<EnregistrementDeCraft> chargerTous();

    boolean insererSiAbsent(EnregistrementDeCraft enregistrement);

    void mettreAJourDetenteur(IdentifiantArme arme, UUID detenteur);
}

package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.UUID;

public record EnregistrementDeCraft(
        IdentifiantArme arme,
        UUID instance,
        UUID createur,
        String nomDuCreateur,
        long dateEnMillis,
        UUID detenteur) {

    public EnregistrementDeCraft avecDetenteur(UUID nouveauDetenteur) {
        return new EnregistrementDeCraft(arme, instance, createur, nomDuCreateur, dateEnMillis, nouveauDetenteur);
    }
}

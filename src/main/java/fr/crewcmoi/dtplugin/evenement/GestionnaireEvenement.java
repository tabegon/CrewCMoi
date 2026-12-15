package fr.crewcmoi.dtplugin.evenement;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresPlugin;
import fr.crewcmoi.dtplugin.persistence.DepotDeLEvenement;
import java.util.function.LongSupplier;

public final class GestionnaireEvenement {

    private static final String CLE_DE_L_HEURE_DE_DEPART = "heure_depart";
    private static final long AUCUN_DEPART = -1L;
    private static final long SECONDES_PAR_HEURE = 3600L;

    private final DepotDeLEvenement depot;
    private final ConfigurationCourante configuration;
    private final LongSupplier horlogeEnMillis;
    private volatile long departEnMillis = AUCUN_DEPART;

    public GestionnaireEvenement(DepotDeLEvenement depot, ConfigurationCourante configuration,
                                 LongSupplier horlogeEnMillis) {
        this.depot = depot;
        this.configuration = configuration;
        this.horlogeEnMillis = horlogeEnMillis;
    }

    public void chargerDepuisLeDepot() {
        departEnMillis = depot.lire(CLE_DE_L_HEURE_DE_DEPART).map(Long::parseLong).orElse(AUCUN_DEPART);
    }

    public synchronized boolean demarrer() {
        if (departEnMillis == AUCUN_DEPART) {
            long maintenant = horlogeEnMillis.getAsLong();
            depot.ecrire(CLE_DE_L_HEURE_DE_DEPART, String.valueOf(maintenant));
            departEnMillis = maintenant;
            return true;
        }
        return false;
    }

    public long maintenantEnMillis() {
        return horlogeEnMillis.getAsLong();
    }

    public ChronometreDEvenement chronometre() {
        ParametresPlugin parametres = configuration.parametres();
        long delaiDuPvp = parametres.pvp().delaiEnSecondes();
        long duree = parametres.evenement().dureeEnHeures() * SECONDES_PAR_HEURE;
        if (departEnMillis != AUCUN_DEPART) {
            return ChronometreDEvenement.demarreA(departEnMillis, delaiDuPvp, duree);
        }
        return ChronometreDEvenement.nonDemarre(delaiDuPvp, duree);
    }
}

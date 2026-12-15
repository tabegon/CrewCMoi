package fr.crewcmoi.dtplugin.evenement;

public final class ChronometreDEvenement {

    private static final long AUCUN_DEPART = -1L;
    private static final long MILLISECONDES_PAR_SECONDE = 1000L;

    private final long departEnMillis;
    private final long delaiDuPvpEnSecondes;
    private final long dureeEnSecondes;

    private ChronometreDEvenement(long departEnMillis, long delaiDuPvpEnSecondes, long dureeEnSecondes) {
        this.departEnMillis = departEnMillis;
        this.delaiDuPvpEnSecondes = delaiDuPvpEnSecondes;
        this.dureeEnSecondes = dureeEnSecondes;
    }

    public static ChronometreDEvenement nonDemarre(long delaiDuPvpEnSecondes, long dureeEnSecondes) {
        return new ChronometreDEvenement(AUCUN_DEPART, delaiDuPvpEnSecondes, dureeEnSecondes);
    }

    public static ChronometreDEvenement demarreA(long departEnMillis, long delaiDuPvpEnSecondes, long dureeEnSecondes) {
        return new ChronometreDEvenement(departEnMillis, delaiDuPvpEnSecondes, dureeEnSecondes);
    }

    public boolean estDemarre() {
        return departEnMillis != AUCUN_DEPART;
    }

    public PhaseEvenement phase(long maintenantEnMillis) {
        if (estDemarre()) {
            return phaseSelonLeTempsEcoule(secondesEcoulees(maintenantEnMillis));
        }
        return PhaseEvenement.NON_DEMARRE;
    }

    public boolean pvpEstActif(long maintenantEnMillis) {
        PhaseEvenement phase = phase(maintenantEnMillis);
        return phase == PhaseEvenement.PVP_ACTIF || phase == PhaseEvenement.TERMINE;
    }

    public long secondesAvantLePvp(long maintenantEnMillis) {
        if (estDemarre()) {
            return Math.max(0L, delaiDuPvpEnSecondes - secondesEcoulees(maintenantEnMillis));
        }
        return delaiDuPvpEnSecondes;
    }

    public long secondesAvantLaFin(long maintenantEnMillis) {
        if (estDemarre()) {
            return Math.max(0L, dureeEnSecondes - secondesEcoulees(maintenantEnMillis));
        }
        return dureeEnSecondes;
    }

    private long secondesEcoulees(long maintenantEnMillis) {
        return Math.max(0L, (maintenantEnMillis - departEnMillis) / MILLISECONDES_PAR_SECONDE);
    }

    private PhaseEvenement phaseSelonLeTempsEcoule(long secondesEcoulees) {
        if (secondesEcoulees >= dureeEnSecondes) {
            return PhaseEvenement.TERMINE;
        }
        if (secondesEcoulees >= delaiDuPvpEnSecondes) {
            return PhaseEvenement.PVP_ACTIF;
        }
        return PhaseEvenement.PVP_DESACTIVE;
    }
}

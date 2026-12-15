package fr.crewcmoi.dtplugin.config;

public record ParametresPlugin(
        Evenement evenement,
        Pvp pvp,
        Suivi suivi,
        Persistance persistance,
        ParametresArmes armes) {

    private static final long SECONDES_PAR_HEURE = 3600L;

    public ParametresPlugin {
        long dureeEnSecondes = evenement.dureeEnHeures() * SECONDES_PAR_HEURE;
        if (pvp.delaiEnSecondes() >= dureeEnSecondes) {
            throw new ErreurDeConfiguration("pvp.delay-seconds (" + pvp.delaiEnSecondes()
                    + ") doit être inférieur à la durée de l'événement (" + dureeEnSecondes + " secondes)");
        }
    }

    public record Evenement(int dureeEnHeures) {
        public Evenement {
            Verifications.exigerEntierPositif("event.duration-hours", dureeEnHeures);
        }
    }

    public record Pvp(int delaiEnSecondes) {
        public Pvp {
            Verifications.exigerEntierPositifOuNul("pvp.delay-seconds", delaiEnSecondes);
        }
    }

    public record Suivi(int intervalleEnTicks) {
        public Suivi {
            Verifications.exigerEntierEntre("tracking.refresh-interval-ticks", intervalleEnTicks, 5, 200);
        }
    }

    public record Persistance(String nomDuFichier) {
        public Persistance {
            Verifications.exigerNomDeFichierSimple("persistence.database-file", nomDuFichier);
        }
    }
}

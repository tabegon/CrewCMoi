package fr.crewcmoi.dtplugin.persistence;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ExecuteurDEcriture implements Executor {

    private static final long DELAI_D_ARRET_EN_SECONDES = 15L;

    private final ExecutorService service = Executors.newSingleThreadExecutor(
            tache -> new Thread(tache, "DTPlugin-Ecriture"));
    private final Logger journal;

    public ExecuteurDEcriture(Logger journal) {
        this.journal = journal;
    }

    @Override
    public void execute(Runnable tache) {
        service.execute(() -> lancerEtJournaliserLesErreurs(tache));
    }

    public void arreterEnAttendantLesEcrituresEnCours() {
        service.shutdown();
        try {
            if (!service.awaitTermination(DELAI_D_ARRET_EN_SECONDES, TimeUnit.SECONDS)) {
                journal.severe("Des écritures n'ont pas pu se terminer avant l'arrêt du plugin");
            }
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
            journal.log(Level.SEVERE, "Arrêt interrompu pendant l'attente des écritures", interruption);
        }
    }

    private void lancerEtJournaliserLesErreurs(Runnable tache) {
        try {
            tache.run();
        } catch (RuntimeException erreur) {
            journal.log(Level.SEVERE, "Écriture asynchrone échouée", erreur);
        }
    }
}

package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.persistence.ErreurDeStockage;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RegistreDesCrafts {

    private final StockageDesCrafts stockage;
    private final Executor ecritureAsynchrone;
    private final Logger journal;
    private final Map<IdentifiantArme, EnregistrementDeCraft> enregistrements = new EnumMap<>(IdentifiantArme.class);

    public RegistreDesCrafts(StockageDesCrafts stockage, Executor ecritureAsynchrone, Logger journal) {
        this.stockage = stockage;
        this.ecritureAsynchrone = ecritureAsynchrone;
        this.journal = journal;
    }

    public synchronized void chargerDepuisLeStockage() {
        enregistrements.clear();
        for (EnregistrementDeCraft enregistrement : stockage.chargerTous()) {
            enregistrements.put(enregistrement.arme(), enregistrement);
        }
    }

    public synchronized boolean armeDejaFabriquee(IdentifiantArme arme) {
        return enregistrements.containsKey(arme);
    }

    public synchronized ResultatDeCraft enregistrerLeCraft(EnregistrementDeCraft nouveau) {
        if (enregistrements.containsKey(nouveau.arme())) {
            return ResultatDeCraft.DEJA_FABRIQUEE;
        }
        return inscrireDansLeStockage(nouveau);
    }

    public synchronized boolean instanceEstCelleDeLArme(IdentifiantArme arme, UUID instance) {
        EnregistrementDeCraft enregistrement = enregistrements.get(arme);
        return enregistrement != null && enregistrement.instance().equals(instance);
    }

    public synchronized Optional<EnregistrementDeCraft> recupererEnregistrement(IdentifiantArme arme) {
        return Optional.ofNullable(enregistrements.get(arme));
    }

    public synchronized Optional<UUID> recupererDetenteur(IdentifiantArme arme) {
        EnregistrementDeCraft enregistrement = enregistrements.get(arme);
        if (enregistrement != null) {
            return Optional.ofNullable(enregistrement.detenteur());
        }
        return Optional.empty();
    }

    public synchronized void definirDetenteur(IdentifiantArme arme, UUID nouveauDetenteur) {
        EnregistrementDeCraft enregistrement = enregistrements.get(arme);
        if (enregistrement != null && !Objects.equals(enregistrement.detenteur(), nouveauDetenteur)) {
            enregistrements.put(arme, enregistrement.avecDetenteur(nouveauDetenteur));
            ecritureAsynchrone.execute(() -> stockage.mettreAJourDetenteur(arme, nouveauDetenteur));
        }
    }

    public synchronized int nombreDArmesFabriquees() {
        return enregistrements.size();
    }

    public synchronized List<IdentifiantArme> armesEncoreDisponibles() {
        return Arrays.stream(IdentifiantArme.values())
                .filter(arme -> !enregistrements.containsKey(arme))
                .toList();
    }

    private ResultatDeCraft inscrireDansLeStockage(EnregistrementDeCraft nouveau) {
        try {
            if (stockage.insererSiAbsent(nouveau)) {
                enregistrements.put(nouveau.arme(), nouveau);
                return ResultatDeCraft.ENREGISTRE;
            }
            return ResultatDeCraft.DEJA_FABRIQUEE;
        } catch (ErreurDeStockage erreur) {
            journal.log(Level.SEVERE, "Sauvegarde du craft impossible pour " + nouveau.arme().cleTechnique(), erreur);
            return ResultatDeCraft.ERREUR_DE_SAUVEGARDE;
        }
    }
}

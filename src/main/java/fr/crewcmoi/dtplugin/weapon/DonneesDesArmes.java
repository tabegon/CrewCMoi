package fr.crewcmoi.dtplugin.weapon;

import fr.crewcmoi.dtplugin.persistence.DepotDesDonneesDArmes;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public final class DonneesDesArmes {

    private final DepotDesDonneesDArmes depot;
    private final Executor ecritureAsynchrone;
    private final Map<String, Integer> valeurs = new ConcurrentHashMap<>();

    public DonneesDesArmes(DepotDesDonneesDArmes depot, Executor ecritureAsynchrone) {
        this.depot = depot;
        this.ecritureAsynchrone = ecritureAsynchrone;
    }

    public void chargerDepuisLeDepot() {
        valeurs.clear();
        valeurs.putAll(depot.chargerToutes());
    }

    public int lireEntier(IdentifiantArme arme, String cle, int valeurParDefaut) {
        return valeurs.getOrDefault(composerLaCle(arme, cle), valeurParDefaut);
    }

    public void ecrireEntier(IdentifiantArme arme, String cle, int valeur) {
        valeurs.put(composerLaCle(arme, cle), valeur);
        ecritureAsynchrone.execute(() -> depot.ecrire(arme, cle, valeur));
    }

    private String composerLaCle(IdentifiantArme arme, String cle) {
        return arme.cleTechnique() + "/" + cle;
    }
}

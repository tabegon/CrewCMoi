package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class RegistreDesCapacites {

    private final Map<IdentifiantArme, List<Capacite>> capacitesParArme = new EnumMap<>(IdentifiantArme.class);

    public void enregistrer(IdentifiantArme arme, Capacite capacite) {
        capacitesParArme.computeIfAbsent(arme, identifiant -> new ArrayList<>()).add(capacite);
    }

    public List<CapaciteActivable> activablesDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteActivable.class);
    }

    public List<CapaciteSurCoup> surCoupDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteSurCoup.class);
    }

    public List<CapaciteSurElimination> surEliminationDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteSurElimination.class);
    }

    public List<CapaciteSurTir> surTirDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteSurTir.class);
    }

    public List<CapaciteSurImpact> surImpactDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteSurImpact.class);
    }

    public List<CapaciteSurMortDuDetenteur> surMortDuDetenteurDe(IdentifiantArme arme) {
        return capacitesDeType(arme, CapaciteSurMortDuDetenteur.class);
    }

    public Map<IdentifiantArme, List<CapaciteSynchronisee>> toutesLesSynchronisees() {
        Map<IdentifiantArme, List<CapaciteSynchronisee>> synchronisees = new EnumMap<>(IdentifiantArme.class);
        for (IdentifiantArme arme : capacitesParArme.keySet()) {
            List<CapaciteSynchronisee> capacites = capacitesDeType(arme, CapaciteSynchronisee.class);
            if (!capacites.isEmpty()) {
                synchronisees.put(arme, capacites);
            }
        }
        return synchronisees;
    }

    private <T extends Capacite> List<T> capacitesDeType(IdentifiantArme arme, Class<T> type) {
        return capacitesParArme.getOrDefault(arme, List.of()).stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }
}

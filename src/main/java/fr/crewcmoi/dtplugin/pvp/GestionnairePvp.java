package fr.crewcmoi.dtplugin.pvp;

import fr.crewcmoi.dtplugin.evenement.GestionnaireEvenement;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.persistence.DepotDeLEvenement;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import java.util.concurrent.Executor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class GestionnairePvp {

    private static final String CLE_DE_L_ANNONCE = "pvp_annonce_faite";
    private static final long INTERVALLE_DE_SURVEILLANCE_EN_TICKS = 20L;

    private final Plugin plugin;
    private final GestionnaireEvenement evenement;
    private final GestionnaireDeMessages messages;
    private final DepotDeLEvenement depot;
    private final Executor ecritureAsynchrone;
    private volatile boolean activationAnnoncee;
    private final Map<UUID, Boolean> exceptionsIndividuelles = new ConcurrentHashMap<>();
    private static final String CLE_DES_EXCEPTIONS_PVP = "pvp_exceptions_individuelles";

    public GestionnairePvp(Plugin plugin, GestionnaireEvenement evenement, GestionnaireDeMessages messages,
                           DepotDeLEvenement depot, Executor ecritureAsynchrone) {
        this.plugin = plugin;
        this.evenement = evenement;
        this.messages = messages;
        this.depot = depot;
        this.ecritureAsynchrone = ecritureAsynchrone;
    }

    public void chargerDepuisLeDepot() {
        activationAnnoncee = depot.lire(CLE_DE_L_ANNONCE).isPresent();
        exceptionsIndividuelles.clear();
        depot.lire(CLE_DES_EXCEPTIONS_PVP).ifPresent(this::chargerLesExceptions);
    }

    public boolean pvpEstActif() {
        return evenement.chronometre().pvpEstActif(evenement.maintenantEnMillis());
    }

    public boolean pvpEstActifPour(UUID joueur) {
        return exceptionsIndividuelles.getOrDefault(joueur, pvpEstActif());
    }

    public void definirLePvp(UUID joueur, boolean actif) {
        exceptionsIndividuelles.put(joueur, actif);
        sauvegarderLesExceptions();
    }

    public void retirerLaReglePvp(UUID joueur) {
        exceptionsIndividuelles.remove(joueur);
        sauvegarderLesExceptions();
    }

    public Map<UUID, Boolean> exceptionsPvp() {
        return Map.copyOf(exceptionsIndividuelles);
    }

    private void chargerLesExceptions(String valeur) {
        for (String entree : valeur.split(",")) {
            String[] morceaux = entree.split(":", 2);
            if (morceaux.length == 2) {
                try { exceptionsIndividuelles.put(UUID.fromString(morceaux[0]), Boolean.parseBoolean(morceaux[1])); }
                catch (IllegalArgumentException ignore) { }
            }
        }
    }

    private void sauvegarderLesExceptions() {
        String valeur = exceptionsIndividuelles.entrySet().stream()
                .map(entree -> entree.getKey() + ":" + entree.getValue())
                .collect(java.util.stream.Collectors.joining(","));
        ecritureAsynchrone.execute(() -> depot.ecrire(CLE_DES_EXCEPTIONS_PVP, valeur));
    }

    public long secondesAvantLePvp() {
        return evenement.chronometre().secondesAvantLePvp(evenement.maintenantEnMillis());
    }

    public void demarrerLaSurveillance() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::annoncerLActivationSiNecessaire,
                INTERVALLE_DE_SURVEILLANCE_EN_TICKS, INTERVALLE_DE_SURVEILLANCE_EN_TICKS);
    }

    private void annoncerLActivationSiNecessaire() {
        if (pvpEstActif() && !activationAnnoncee) {
            activationAnnoncee = true;
            messages.diffuser(CleDeMessage.PVP_ACTIVE, Map.of());
            ecritureAsynchrone.execute(() -> depot.ecrire(CLE_DE_L_ANNONCE, "true"));
        }
    }
}

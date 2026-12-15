package fr.crewcmoi.dtplugin.pvp;

import fr.crewcmoi.dtplugin.evenement.GestionnaireEvenement;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.persistence.DepotDeLEvenement;
import java.util.Map;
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
    }

    public boolean pvpEstActif() {
        return evenement.chronometre().pvpEstActif(evenement.maintenantEnMillis());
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

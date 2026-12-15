package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.player.EffetsPermanents;
import fr.crewcmoi.dtplugin.player.SuiviDesDetenteurs;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class ConnexionListener implements Listener {

    private final SuiviDesDetenteurs suivi;
    private final EffetsPermanents effets;

    public ConnexionListener(SuiviDesDetenteurs suivi, EffetsPermanents effets) {
        this.suivi = suivi;
        this.effets = effets;
    }

    @EventHandler
    public void quandUnJoueurSeConnecte(PlayerJoinEvent evenement) {
        suivi.planifierUneActualisation(evenement.getPlayer());
    }

    @EventHandler
    public void quandUnJoueurSeDeconnecte(PlayerQuitEvent evenement) {
        effets.oublier(evenement.getPlayer().getUniqueId());
    }

    @EventHandler
    public void quandUnJoueurChangeDeMonde(PlayerChangedWorldEvent evenement) {
        suivi.planifierUneActualisation(evenement.getPlayer());
    }

    @EventHandler
    public void quandUnJoueurReapparait(PlayerRespawnEvent evenement) {
        suivi.planifierUneActualisation(evenement.getPlayer());
    }
}

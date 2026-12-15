package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.combat.GestionnaireDEtourdissement;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class EtourdissementListener implements Listener {

    private final GestionnaireDEtourdissement etourdissements;

    public EtourdissementListener(GestionnaireDEtourdissement etourdissements) {
        this.etourdissements = etourdissements;
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurBouge(PlayerMoveEvent evenement) {
        if (etourdissements.estEtourdi(evenement.getPlayer().getUniqueId())) {
            evenement.setTo(figerLeDeplacement(evenement.getFrom(), evenement.getTo()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUneEntiteEtourdieAttaque(EntityDamageByEntityEvent evenement) {
        if (etourdissements.estEtourdi(evenement.getDamager().getUniqueId())) {
            evenement.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void quandUnJoueurEtourdiUtiliseUnObjet(PlayerInteractEvent evenement) {
        if (etourdissements.estEtourdi(evenement.getPlayer().getUniqueId())) {
            evenement.setCancelled(true);
        }
    }

    private Location figerLeDeplacement(Location depart, Location arrivee) {
        Location figee = depart.clone();
        figee.setYaw(arrivee.getYaw());
        figee.setPitch(arrivee.getPitch());
        if (arrivee.getY() < depart.getY()) {
            figee.setY(arrivee.getY());
        }
        return figee;
    }
}

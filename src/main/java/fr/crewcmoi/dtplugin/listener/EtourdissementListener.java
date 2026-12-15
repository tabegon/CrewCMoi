package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.combat.GestionnaireDEtourdissement;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import io.papermc.paper.event.entity.EntityMoveEvent;

public final class EtourdissementListener implements Listener {

    private final GestionnaireDEtourdissement etourdissements;

    public EtourdissementListener(GestionnaireDEtourdissement etourdissements) {
        this.etourdissements = etourdissements;
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUneEntiteBouge(EntityMoveEvent evenement) {
        if (etourdissements.estEtourdi(evenement.getEntity().getUniqueId())) {
            evenement.setCancelled(true);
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

}

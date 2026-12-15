package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.player.SuiviDesDetenteurs;
import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;

public final class InventaireListener implements Listener {

    private final SuiviDesDetenteurs suivi;
    private final MarqueurDArme marqueur;

    public InventaireListener(SuiviDesDetenteurs suivi, MarqueurDArme marqueur) {
        this.suivi = suivi;
        this.marqueur = marqueur;
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurRamasseUnObjet(EntityPickupItemEvent evenement) {
        if (evenement.getEntity() instanceof Player joueur && marqueur.possedeUneMarque(evenement.getItem().getItemStack())) {
            suivi.planifierUneActualisation(joueur);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurJetteUnObjet(PlayerDropItemEvent evenement) {
        if (marqueur.possedeUneMarque(evenement.getItemDrop().getItemStack())) {
            suivi.planifierUneActualisation(evenement.getPlayer());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurClique(InventoryClickEvent evenement) {
        boolean objetConcerne = marqueur.possedeUneMarque(evenement.getCurrentItem())
                || marqueur.possedeUneMarque(evenement.getCursor());
        if (objetConcerne && evenement.getWhoClicked() instanceof Player joueur) {
            suivi.planifierUneActualisation(joueur);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurGlisseDesObjets(InventoryDragEvent evenement) {
        if (marqueur.possedeUneMarque(evenement.getOldCursor()) && evenement.getWhoClicked() instanceof Player joueur) {
            suivi.planifierUneActualisation(joueur);
        }
    }

    @EventHandler
    public void quandUnJoueurFermeUnInventaire(InventoryCloseEvent evenement) {
        if (evenement.getPlayer() instanceof Player joueur) {
            suivi.planifierUneActualisation(joueur);
        }
    }
}

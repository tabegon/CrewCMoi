package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class MeuleListener implements Listener {

    private final MarqueurDArme marqueur;

    public MeuleListener(MarqueurDArme marqueur) {
        this.marqueur = marqueur;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void quandUnJoueurUtiliseUneMeule(InventoryClickEvent evenement) {
        if (evenement.getView().getTopInventory().getType() != InventoryType.GRINDSTONE) {
            return;
        }
        var inventaire = evenement.getView().getTopInventory();
        if (marqueur.possedeUneMarque(inventaire.getItem(0))
                || marqueur.possedeUneMarque(inventaire.getItem(1))
                || marqueur.possedeUneMarque(evenement.getCurrentItem())
                || marqueur.possedeUneMarque(evenement.getCursor())) {
            evenement.setCancelled(true);
            if (evenement.getWhoClicked() instanceof Player joueur) {
                joueur.sendMessage("§cLes armes légendaires ne peuvent pas être utilisées dans une meule.");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void quandUnJoueurDeplaceUnObjetDansUneMeule(InventoryDragEvent evenement) {
        if (evenement.getView().getTopInventory().getType() != InventoryType.GRINDSTONE) return;
        if (marqueur.possedeUneMarque(evenement.getOldCursor())) {
            evenement.setCancelled(true);
            if (evenement.getWhoClicked() instanceof Player joueur) {
                joueur.sendMessage("§cLes armes légendaires ne peuvent pas être utilisées dans une meule.");
            }
        }
    }
}

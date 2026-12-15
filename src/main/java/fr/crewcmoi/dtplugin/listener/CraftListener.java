package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.craft.GestionnaireDeCrafts;
import fr.crewcmoi.dtplugin.craft.ServiceDeCraft;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.Recipe;

public final class CraftListener implements Listener {

    private final GestionnaireDeCrafts gestionnaireDeCrafts;
    private final ServiceDeCraft service;

    public CraftListener(GestionnaireDeCrafts gestionnaireDeCrafts, ServiceDeCraft service) {
        this.gestionnaireDeCrafts = gestionnaireDeCrafts;
        this.service = service;
    }

    @EventHandler
    public void quandLaGrilleDeCraftChange(PrepareItemCraftEvent evenement) {
        Optional<IdentifiantArme> arme = identifierLArme(evenement.getRecipe());
        if (arme.isPresent() && evenement.getView().getPlayer() instanceof Player joueur) {
            service.proposerLeResultat(joueur, evenement.getInventory(), arme.get());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void quandUnCraftEstRecupere(CraftItemEvent evenement) {
        Optional<IdentifiantArme> arme = identifierLArme(evenement.getRecipe());
        if (arme.isPresent() && evenement.getWhoClicked() instanceof Player joueur) {
            evenement.setCancelled(!craftEstAccepte(evenement, joueur, arme.get()));
        }
    }

    private Optional<IdentifiantArme> identifierLArme(Recipe recette) {
        return Optional.ofNullable(recette).flatMap(gestionnaireDeCrafts::identifierLArmeDeLaRecette);
    }

    private boolean craftEstAccepte(CraftItemEvent evenement, Player joueur, IdentifiantArme arme) {
        return estUnClicSimpleAvecCurseurVide(evenement)
                && service.accepterLeCraft(joueur, arme, evenement.getCurrentItem(), evenement.getInventory().getMatrix());
    }

    private boolean estUnClicSimpleAvecCurseurVide(CraftItemEvent evenement) {
        ClickType clic = evenement.getClick();
        boolean clicSimple = clic == ClickType.LEFT || clic == ClickType.RIGHT;
        return clicSimple && evenement.getCursor().getType().isAir();
    }
}

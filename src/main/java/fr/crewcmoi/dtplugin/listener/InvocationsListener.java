package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.pvp.GestionnairePvp;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public final class InvocationsListener implements Listener {

    private final SuiviDesWardens wardens;
    private final GestionnairePvp pvp;

    public InvocationsListener(SuiviDesWardens wardens, GestionnairePvp pvp) {
        this.wardens = wardens;
        this.pvp = pvp;
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnWardenChoisitUneCible(EntityTargetLivingEntityEvent evenement) {
        Optional<UUID> proprietaire = wardens.proprietaireDe(evenement.getEntity());
        if (proprietaire.isPresent() && evenement.getTarget() != null) {
            if (cibleEstInterdite(evenement.getTarget(), proprietaire.get())) {
                evenement.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void quandUnWardenBlesseSonProprietaire(EntityDamageByEntityEvent evenement) {
        Optional<UUID> proprietaire = wardens.proprietaireDe(evenement.getDamager());
        if (proprietaire.isPresent() && cibleEstInterdite(evenement.getEntity(), proprietaire.get())) {
            evenement.setCancelled(true);
        }
    }

    @EventHandler
    public void quandUnWardenMeurt(EntityDeathEvent evenement) {
        LivingEntity entite = evenement.getEntity();
        if (wardens.estUneInvocation(entite)) {
            evenement.getDrops().clear();
            evenement.setDroppedExp(0);
            wardens.oublier(entite.getUniqueId());
        }
    }

    private boolean cibleEstInterdite(Entity cible, UUID proprietaire) {
        boolean estLeProprietaire = cible.getUniqueId().equals(proprietaire);
        boolean estUnJoueurProtegeParLePvp = cible instanceof Player && !pvp.pvpEstActif();
        return estLeProprietaire || estUnJoueurProtegeParLePvp;
    }
}

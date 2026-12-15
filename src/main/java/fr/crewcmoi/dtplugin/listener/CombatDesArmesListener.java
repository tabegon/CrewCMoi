package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSurCoup;
import fr.crewcmoi.dtplugin.weapon.ability.RegistreDesCapacites;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public final class CombatDesArmesListener implements Listener {

    private final ArmesDuJoueur armesDuJoueur;
    private final RegistreDesCapacites capacites;
    private final ApplicateurDeDegats applicateur;
    private final GestionnaireDeConfiance confiance;

    public CombatDesArmesListener(ArmesDuJoueur armesDuJoueur, RegistreDesCapacites capacites,
                                  ApplicateurDeDegats applicateur, GestionnaireDeConfiance confiance) {
        this.armesDuJoueur = armesDuJoueur;
        this.capacites = capacites;
        this.applicateur = applicateur;
        this.confiance = confiance;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void quandUneEntiteEstFrappee(EntityDamageByEntityEvent evenement) {
        if (evenement.getDamager() instanceof Player attaquant && evenement.getEntity() instanceof Player victime
                && confiance.estTrusted(attaquant, victime)) {
            evenement.setCancelled(true);
            return;
        }
        if (evenement.getDamager() instanceof Player attaquant && evenement.getEntity() instanceof Player victime
                && bouclierBloque(victime, attaquant)) {
            evenement.setCancelled(true);
            return;
        }
        if (evenement.getDamager() instanceof Player attaquant && estUnCoupDeMelee(evenement)) {
            Optional<ArmePossedee> arme = armesDuJoueur.armeEnMainPrincipale(attaquant);
            if (arme.isPresent()) {
                appliquerLesCapacitesDeCoup(evenement, attaquant, arme.get());
            }
        }
    }

    private boolean bouclierBloque(Player victime, Player attaquant) {
        if (!victime.isBlocking()) return false;
        Vector direction = victime.getEyeLocation().getDirection().normalize();
        Vector versAttaquant = attaquant.getEyeLocation().toVector().subtract(victime.getEyeLocation().toVector()).normalize();
        return direction.dot(versAttaquant) > 0.0;
    }

    private boolean estUnCoupDeMelee(EntityDamageByEntityEvent evenement) {
        return !applicateur.degatsEnCours() && evenement.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK;
    }

    private void appliquerLesCapacitesDeCoup(EntityDamageByEntityEvent evenement, Player attaquant, ArmePossedee arme) {
        for (CapaciteSurCoup capacite : capacites.surCoupDe(arme.identifiant())) {
            if (!evenement.isCancelled()) {
                capacite.apresUnCoup(evenement, attaquant);
            }
        }
    }
}

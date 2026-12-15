package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSurImpact;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSurTir;
import fr.crewcmoi.dtplugin.weapon.ability.RegistreDesCapacites;
import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

public final class ProjectilesDesArmesListener implements Listener {

    private final GestionnaireArmes armes;
    private final RegistreDesCapacites capacites;
    private final SuiviDesProjectiles projectiles;
    private final GestionnaireDeConfiance confiance;

    public ProjectilesDesArmesListener(GestionnaireArmes armes, RegistreDesCapacites capacites,
                                       SuiviDesProjectiles projectiles, GestionnaireDeConfiance confiance) {
        this.armes = armes;
        this.capacites = capacites;
        this.projectiles = projectiles;
        this.confiance = confiance;
    }

    @EventHandler(ignoreCancelled = true)
    public void quandUnJoueurTire(EntityShootBowEvent evenement) {
        if (evenement.getEntity() instanceof Player tireur) {
            Optional<ArmePossedee> arme = armes.identifier(evenement.getBow());
            if (arme.isPresent()) {
                for (CapaciteSurTir capacite : capacites.surTirDe(arme.get().identifiant())) {
                    capacite.apresUnTir(evenement, tireur);
                }
            }
        }
    }

    @EventHandler
    public void quandUnProjectileTouche(ProjectileHitEvent evenement) {
        Optional<InformationsProjectile> informations = projectiles.retrouver(evenement.getEntity().getUniqueId());
        if (informations.isPresent()) {
            for (CapaciteSurImpact capacite : capacites.surImpactDe(informations.get().arme())) {
                capacite.apresUnImpact(evenement, informations.get());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void quandUnProjectileInflige(EntityDamageByEntityEvent evenement) {
        if (evenement.getDamager() instanceof Projectile projectile) {
            if (evenement.getEntity() instanceof Player victime && projectile.getShooter() instanceof Player tireur
                    && confiance.estTrusted(tireur, victime)) {
                evenement.setCancelled(true);
                return;
            }
            projectiles.retrouver(projectile.getUniqueId())
                    .ifPresent(informations -> ajusterLesDegatsDuProjectile(evenement, informations));
        }
    }

    private void ajusterLesDegatsDuProjectile(EntityDamageByEntityEvent evenement, InformationsProjectile informations) {
        if (informations.degatsDirectsRemplaces()) {
            evenement.setCancelled(true);
        } else {
            evenement.setDamage(evenement.getDamage() * informations.multiplicateurDeDegats());
        }
    }
}

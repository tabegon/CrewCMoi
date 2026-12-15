package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.ExplosionControlee;
import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

public final class CapaciteImpactDeLave implements CapaciteSurTir, CapaciteSurImpact {

    private final ConfigurationCourante configuration;
    private final SuiviDesProjectiles projectiles;
    private final ExplosionControlee explosions;
    private final EffetsVisuels effets;

    public CapaciteImpactDeLave(ConfigurationCourante configuration, SuiviDesProjectiles projectiles,
                                ExplosionControlee explosions, EffetsVisuels effets) {
        this.configuration = configuration;
        this.projectiles = projectiles;
        this.explosions = explosions;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "impact_de_lave";
    }

    @Override
    public void apresUnTir(EntityShootBowEvent evenement, Player tireur) {
        if (evenement.getProjectile() instanceof AbstractArrow fleche) {
            projectiles.enregistrer(InformationsProjectile.avecDegatsRemplaces(fleche, IdentifiantArme.LAVA_CROSSBOW, tireur));
        }
    }

    @Override
    public void apresUnImpact(ProjectileHitEvent evenement, InformationsProjectile informations) {
        if (informations.marquerImpactTraite()) {
            faireExploserEnLave(informations);
            informations.projectile().remove();
        }
    }

    private void faireExploserEnLave(InformationsProjectile informations) {
        informations.tireurEnLigne().ifPresent(tireur -> {
            ParametresArmes.LavaCrossbow parametres = configuration.parametresDesArmes().lavaCrossbow();
            Location impact = informations.projectile().getLocation();
            explosions.declencher(tireur, impact, parametres.rayonDExplosion(), parametres.degatsDExplosion(),
                    parametres.secondesDeFeu());
            effets.jouerImpactDeLave(impact);
        });
    }
}

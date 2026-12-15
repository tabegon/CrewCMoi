package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.combat.ExplosionControlee;
import fr.crewcmoi.dtplugin.weapon.combat.FormulesDeCombat;
import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

public final class CapaciteFlecheExplosive implements CapaciteSurTir, CapaciteSurImpact {

    private final ConfigurationCourante configuration;
    private final SuiviDesProjectiles projectiles;
    private final ExplosionControlee explosions;

    public CapaciteFlecheExplosive(ConfigurationCourante configuration, SuiviDesProjectiles projectiles,
                                   ExplosionControlee explosions) {
        this.configuration = configuration;
        this.projectiles = projectiles;
        this.explosions = explosions;
    }

    @Override
    public String identifiant() {
        return "fleche_explosive";
    }

    @Override
    public void apresUnTir(EntityShootBowEvent evenement, Player tireur) {
        if (evenement.getProjectile() instanceof AbstractArrow fleche) {
            projectiles.enregistrer(InformationsProjectile.avecDegatsRemplaces(fleche, IdentifiantArme.ARC_EXPLOSIF, tireur));
        }
    }

    @Override
    public void apresUnImpact(ProjectileHitEvent evenement, InformationsProjectile informations) {
        if (informations.marquerImpactTraite()) {
            faireExploser(informations);
            informations.projectile().remove();
        }
    }

    private void faireExploser(InformationsProjectile informations) {
        informations.tireurEnLigne().ifPresent(tireur -> {
            ParametresArmes.ArcExplosif parametres = configuration.parametresDesArmes().arcExplosif();
            Location impact = informations.projectile().getLocation();
            double degats = FormulesDeCombat.degatsSelonLaDistance(informations.distanceDepuisLOrigine(impact),
                    parametres.degatsDeBase(), parametres.degatsParBloc(), parametres.degatsMaximum());
            explosions.declencher(tireur, impact, parametres.rayonDExplosion(), degats, 0);
        });
    }
}

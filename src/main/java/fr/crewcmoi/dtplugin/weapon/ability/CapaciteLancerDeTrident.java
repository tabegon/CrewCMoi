package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import org.bukkit.Location;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

public final class CapaciteLancerDeTrident implements CapaciteActivable, CapaciteSurImpact {

    private final ConfigurationCourante configuration;
    private final SuiviDesProjectiles projectiles;
    private final EffetsVisuels effets;

    public CapaciteLancerDeTrident(ConfigurationCourante configuration, SuiviDesProjectiles projectiles,
                                   EffetsVisuels effets) {
        this.configuration = configuration;
        this.projectiles = projectiles;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "lancer_de_zeus";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDeLancer();
    }

    @Override
    public boolean activer(Player joueur) {
        if (lancerEstPossible(joueur)) {
            lancerLeTrident(joueur);
            return true;
        }
        return false;
    }

    @Override
    public void apresUnImpact(ProjectileHitEvent evenement, InformationsProjectile informations) {
        if (informations.marquerImpactTraite()) {
            invoquerLEclair(informations);
            informations.projectile().remove();
        }
    }

    private ParametresArmes.TridentDeZeus parametres() {
        return configuration.parametresDesArmes().tridentDeZeus();
    }

    private boolean lancerEstPossible(Player joueur) {
        return !joueur.isInWater() && !joueur.isInRain();
    }

    private void lancerLeTrident(Player joueur) {
        ParametresArmes.TridentDeZeus parametres = parametres();
        Vector vitesse = joueur.getEyeLocation().getDirection().multiply(parametres.vitesseDeLancer());
        Trident trident = joueur.launchProjectile(Trident.class, vitesse);
        trident.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
        projectiles.enregistrer(InformationsProjectile.avecMultiplicateur(trident, IdentifiantArme.TRIDENT_DE_ZEUS,
                joueur, parametres.multiplicateurDeDegats()));
        effets.jouerLancerDeTrident(joueur.getLocation());
    }

    private void invoquerLEclair(InformationsProjectile informations) {
        Location impact = informations.projectile().getLocation();
        LightningStrike eclair = impact.getWorld().strikeLightning(impact);
        informations.tireurEnLigne().ifPresent(eclair::setCausingPlayer);
    }
}

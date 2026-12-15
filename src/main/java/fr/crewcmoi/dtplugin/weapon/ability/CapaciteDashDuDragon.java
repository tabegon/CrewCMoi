package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class CapaciteDashDuDragon implements CapaciteActivable {

    private static final double ELEVATION_MINIMALE = 0.15;

    private final ConfigurationCourante configuration;
    private final EffetsVisuels effets;

    public CapaciteDashDuDragon(ConfigurationCourante configuration, EffetsVisuels effets) {
        this.configuration = configuration;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "dash_du_dragon";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDuDash();
    }

    @Override
    public boolean activer(Player joueur) {
        Vector direction = joueur.getEyeLocation().getDirection();
        direction.setY(Math.max(direction.getY(), ELEVATION_MINIMALE));
        joueur.setVelocity(direction.normalize().multiply(parametres().forceDuDash()));
        joueur.setFallDistance(0.0f);
        effets.jouerDash(joueur.getLocation());
        return true;
    }

    private ParametresArmes.EnderdragonSword parametres() {
        return configuration.parametresDesArmes().enderdragonSword();
    }
}

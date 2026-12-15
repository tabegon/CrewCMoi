package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import org.bukkit.entity.Player;
import org.bukkit.entity.WitherSkull;
import org.bukkit.util.Vector;

public final class CapaciteCranesDeWither implements CapaciteActivable {

    private final ConfigurationCourante configuration;
    private final SuiviDesProjectiles projectiles;
    private final EffetsVisuels effets;

    public CapaciteCranesDeWither(ConfigurationCourante configuration, SuiviDesProjectiles projectiles,
                                  EffetsVisuels effets) {
        this.configuration = configuration;
        this.projectiles = projectiles;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "cranes_de_wither";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDesCranes();
    }

    @Override
    public boolean activer(Player joueur) {
        Vector direction = joueur.getEyeLocation().getDirection();
        WitherSkull crane = joueur.launchProjectile(WitherSkull.class, direction);
        crane.setDirection(direction);
        crane.setYield(0.0f);
        crane.setIsIncendiary(false);
        projectiles.enregistrer(InformationsProjectile.avecPortee(crane, IdentifiantArme.WITHER_SWORD, joueur,
                parametres().porteeDesCranes()));
        effets.jouerLancerDeCrane(joueur.getLocation());
        return true;
    }

    private ParametresArmes.WitherSword parametres() {
        return configuration.parametresDesArmes().witherSword();
    }
}

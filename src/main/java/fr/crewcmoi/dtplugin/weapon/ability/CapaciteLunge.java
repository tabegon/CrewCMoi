package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class CapaciteLunge implements CapaciteActivable {

    private static final double DISTANCE_DE_TOUCHE = 2.0;
    private static final double RAYON_DE_TOUCHE = 2.0;
    private static final double ELEVATION_MINIMALE = 0.1;

    private final ConfigurationCourante configuration;
    private final FiltreDeCibles filtre;
    private final ApplicateurDeDegats applicateur;
    private final EffetsVisuels effets;

    public CapaciteLunge(ConfigurationCourante configuration, FiltreDeCibles filtre, ApplicateurDeDegats applicateur,
                         EffetsVisuels effets) {
        this.configuration = configuration;
        this.filtre = filtre;
        this.applicateur = applicateur;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "lunge";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDuLunge();
    }

    @Override
    public boolean activer(Player joueur) {
        Vector direction = joueur.getEyeLocation().getDirection();
        blesserLesCiblesDevant(joueur, direction);
        Vector impulsion = direction.clone();
        impulsion.setY(Math.max(impulsion.getY(), ELEVATION_MINIMALE));
        joueur.setVelocity(impulsion.normalize().multiply(parametres().forceDuLunge()));
        joueur.setFallDistance(0.0f);
        effets.jouerDash(joueur.getLocation());
        return true;
    }

    private ParametresArmes.Spear parametres() {
        return configuration.parametresDesArmes().spear();
    }

    private void blesserLesCiblesDevant(Player joueur, Vector direction) {
        Location centre = joueur.getEyeLocation().add(direction.clone().multiply(DISTANCE_DE_TOUCHE));
        for (LivingEntity cible : centre.getWorld().getNearbyLivingEntities(centre, RAYON_DE_TOUCHE)) {
            if (filtre.cibleValide(joueur, cible)) {
                applicateur.infliger(cible, parametres().degatsDuLunge(), joueur);
            }
        }
    }
}

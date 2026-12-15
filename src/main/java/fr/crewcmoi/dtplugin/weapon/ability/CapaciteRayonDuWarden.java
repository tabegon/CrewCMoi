package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.ServiceDeRayon;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class CapaciteRayonDuWarden implements CapaciteActivable {

    private static final double RAYON_DE_TOUCHE = 1.0;

    private final ConfigurationCourante configuration;
    private final ServiceDeRayon rayon;
    private final FiltreDeCibles filtre;
    private final ApplicateurDeDegats applicateur;
    private final EffetsVisuels effets;

    public CapaciteRayonDuWarden(ConfigurationCourante configuration, ServiceDeRayon rayon, FiltreDeCibles filtre,
                                 ApplicateurDeDegats applicateur, EffetsVisuels effets) {
        this.configuration = configuration;
        this.rayon = rayon;
        this.filtre = filtre;
        this.applicateur = applicateur;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "rayon_du_warden";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDuRayon();
    }

    @Override
    public boolean activer(Player joueur) {
        Set<UUID> cibleDejaTouchees = new HashSet<>();
        effets.jouerSonDuRayonDuWarden(joueur.getLocation());
        for (Location point : rayon.parcourir(joueur, parametres().porteeDuRayon())) {
            effets.jouerPointDuRayonDuWarden(point);
            blesserLesCiblesDuPoint(joueur, point, cibleDejaTouchees);
        }
        return true;
    }

    private ParametresArmes.WardenSword parametres() {
        return configuration.parametresDesArmes().wardenSword();
    }

    private void blesserLesCiblesDuPoint(Player joueur, Location point, Set<UUID> cibleDejaTouchees) {
        for (LivingEntity cible : point.getWorld().getNearbyLivingEntities(point, RAYON_DE_TOUCHE)) {
            if (filtre.cibleValide(joueur, cible) && cibleDejaTouchees.add(cible.getUniqueId())) {
                applicateur.infliger(cible, parametres().degatsDuRayon(), joueur);
            }
        }
    }
}

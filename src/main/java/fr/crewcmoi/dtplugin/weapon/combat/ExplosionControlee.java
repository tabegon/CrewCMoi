package fr.crewcmoi.dtplugin.weapon.combat;

import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class ExplosionControlee {

    private static final int TICKS_PAR_SECONDE = 20;

    private final FiltreDeCibles filtre;
    private final ApplicateurDeDegats applicateur;
    private final EffetsVisuels effets;

    public ExplosionControlee(FiltreDeCibles filtre, ApplicateurDeDegats applicateur, EffetsVisuels effets) {
        this.filtre = filtre;
        this.applicateur = applicateur;
        this.effets = effets;
    }

    public void declencher(Player tireur, Location centre, double rayon, double degats, int secondesDeFeu) {
        effets.jouerExplosion(centre);
        for (LivingEntity cible : centre.getWorld().getNearbyLivingEntities(centre, rayon)) {
            if (filtre.cibleValide(tireur, cible)) {
                blesser(tireur, cible, degats, secondesDeFeu);
            }
        }
    }

    private void blesser(Player tireur, LivingEntity cible, double degats, int secondesDeFeu) {
        applicateur.infliger(cible, degats, tireur);
        if (secondesDeFeu > 0) {
            cible.setFireTicks(secondesDeFeu * TICKS_PAR_SECONDE);
        }
    }
}

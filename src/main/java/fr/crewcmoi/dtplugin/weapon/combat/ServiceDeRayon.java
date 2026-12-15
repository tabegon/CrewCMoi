package fr.crewcmoi.dtplugin.weapon.combat;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class ServiceDeRayon {

    private static final double PAS_EN_BLOCS = 0.5;

    public List<Location> parcourir(Player joueur, double portee) {
        Vector pas = joueur.getEyeLocation().getDirection().normalize().multiply(PAS_EN_BLOCS);
        Location courant = joueur.getEyeLocation();
        List<Location> points = new ArrayList<>();
        double distanceParcourue = 0.0;
        boolean passageLibre = true;
        while (passageLibre && distanceParcourue < portee) {
            courant.add(pas);
            distanceParcourue += PAS_EN_BLOCS;
            passageLibre = courant.getBlock().isPassable();
            if (passageLibre) {
                points.add(courant.clone());
            }
        }
        return points;
    }
}

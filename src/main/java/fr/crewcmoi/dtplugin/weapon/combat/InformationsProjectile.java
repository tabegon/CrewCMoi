package fr.crewcmoi.dtplugin.weapon.combat;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public record InformationsProjectile(
        Projectile projectile,
        IdentifiantArme arme,
        UUID tireur,
        Location origine,
        long creeLeEnMillis,
        double portee,
        boolean degatsDirectsRemplaces,
        double multiplicateurDeDegats,
        AtomicBoolean impactTraite) {

    private static final double SANS_PORTEE_MAXIMALE = 0.0;
    private static final double SANS_MULTIPLICATEUR = 1.0;

    public static InformationsProjectile avecDegatsRemplaces(Projectile projectile, IdentifiantArme arme, Player tireur) {
        return creer(projectile, arme, tireur, SANS_PORTEE_MAXIMALE, true, SANS_MULTIPLICATEUR);
    }

    public static InformationsProjectile avecMultiplicateur(Projectile projectile, IdentifiantArme arme, Player tireur,
                                                            double multiplicateur) {
        return creer(projectile, arme, tireur, SANS_PORTEE_MAXIMALE, false, multiplicateur);
    }

    public static InformationsProjectile avecPortee(Projectile projectile, IdentifiantArme arme, Player tireur,
                                                    double portee) {
        return creer(projectile, arme, tireur, portee, false, SANS_MULTIPLICATEUR);
    }

    public boolean marquerImpactTraite() {
        return impactTraite.compareAndSet(false, true);
    }

    public double distanceDepuisLOrigine(Location position) {
        if (origine.getWorld() != null && origine.getWorld().equals(position.getWorld())) {
            return origine.distance(position);
        }
        return 0.0;
    }

    public Optional<Player> tireurEnLigne() {
        return Optional.ofNullable(Bukkit.getPlayer(tireur));
    }

    private static InformationsProjectile creer(Projectile projectile, IdentifiantArme arme, Player tireur, double portee,
                                                boolean degatsDirectsRemplaces, double multiplicateur) {
        return new InformationsProjectile(projectile, arme, tireur.getUniqueId(), tireur.getEyeLocation(),
                System.currentTimeMillis(), portee, degatsDirectsRemplaces, multiplicateur, new AtomicBoolean(false));
    }
}

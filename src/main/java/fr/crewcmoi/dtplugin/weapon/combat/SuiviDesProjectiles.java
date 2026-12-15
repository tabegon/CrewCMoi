package fr.crewcmoi.dtplugin.weapon.combat;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class SuiviDesProjectiles {

    private static final long DUREE_DE_VIE_MAXIMALE_EN_MILLIS = 60_000L;
    private static final long DELAI_DE_GRACE_EN_MILLIS = 2_000L;
    private static final long INTERVALLE_DE_SURVEILLANCE_EN_TICKS = 2L;

    private final Plugin plugin;
    private final Map<UUID, InformationsProjectile> projectiles = new ConcurrentHashMap<>();

    public SuiviDesProjectiles(Plugin plugin) {
        this.plugin = plugin;
    }

    public void demarrerLaSurveillance() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::surveiller,
                INTERVALLE_DE_SURVEILLANCE_EN_TICKS, INTERVALLE_DE_SURVEILLANCE_EN_TICKS);
    }

    public void enregistrer(InformationsProjectile informations) {
        projectiles.put(informations.projectile().getUniqueId(), informations);
    }

    public Optional<InformationsProjectile> retrouver(UUID identifiantDuProjectile) {
        return Optional.ofNullable(projectiles.get(identifiantDuProjectile));
    }

    private void surveiller() {
        for (InformationsProjectile informations : projectiles.values()) {
            if (aDepasseSaPorteeMaximale(informations)) {
                informations.projectile().remove();
            }
        }
        projectiles.values().removeIf(this::peutEtreOublie);
    }

    private boolean aDepasseSaPorteeMaximale(InformationsProjectile informations) {
        if (informations.portee() > 0 && informations.projectile().isValid()) {
            double distance = informations.distanceDepuisLOrigine(informations.projectile().getLocation());
            return FormulesDeCombat.distanceDepasseLaPortee(distance, informations.portee());
        }
        return false;
    }

    private boolean peutEtreOublie(InformationsProjectile informations) {
        long age = System.currentTimeMillis() - informations.creeLeEnMillis();
        if (age > DUREE_DE_VIE_MAXIMALE_EN_MILLIS) {
            informations.projectile().remove();
            return true;
        }
        return !informations.projectile().isValid() && age > DELAI_DE_GRACE_EN_MILLIS;
    }
}

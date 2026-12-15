package fr.crewcmoi.dtplugin.weapon.combat;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;

public final class EffetsVisuels {

    private static final float VOLUME_NORMAL = 1.0f;
    private static final float HAUTEUR_NORMALE = 1.0f;

    public void jouerExplosion(Location lieu) {
        lieu.getWorld().spawnParticle(Particle.EXPLOSION, lieu, 1);
        lieu.getWorld().playSound(lieu, Sound.ENTITY_GENERIC_EXPLODE, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerImpactDeLave(Location lieu) {
        lieu.getWorld().spawnParticle(Particle.LAVA, lieu, 25, 0.6, 0.6, 0.6, 0.0);
        lieu.getWorld().spawnParticle(Particle.FLAME, lieu, 25, 0.6, 0.6, 0.6, 0.02);
    }

    public void jouerPointDuRayonDuWarden(Location lieu) {
        lieu.getWorld().spawnParticle(Particle.SONIC_BOOM, lieu, 1);
    }

    public void jouerSonDuRayonDuWarden(Location lieu) {
        lieu.getWorld().playSound(lieu, Sound.ENTITY_WARDEN_SONIC_BOOM, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerInvocationDuWarden(Location lieu) {
        lieu.getWorld().playSound(lieu, Sound.ENTITY_WARDEN_EMERGE, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerLancerDeTrident(Location lieu) {
        lieu.getWorld().playSound(lieu, Sound.ITEM_TRIDENT_THROW, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerLancerDeCrane(Location lieu) {
        lieu.getWorld().playSound(lieu, Sound.ENTITY_WITHER_SHOOT, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerDash(Location lieu) {
        lieu.getWorld().spawnParticle(Particle.CLOUD, lieu, 15, 0.3, 0.3, 0.3, 0.05);
        lieu.getWorld().playSound(lieu, Sound.ENTITY_ENDER_DRAGON_FLAP, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerSouffleDuDragon(Location lieu) {
        lieu.getWorld().playSound(lieu, Sound.ENTITY_ENDER_DRAGON_GROWL, VOLUME_NORMAL, HAUTEUR_NORMALE);
    }

    public void jouerZoneDeSouffle(Location centre, double rayon) {
        centre.getWorld().spawnParticle(Particle.PORTAL, centre, 150, rayon / 2, 0.8, rayon / 2, 0.15);
        centre.getWorld().spawnParticle(Particle.DRAGON_BREATH, centre, 90, rayon / 2, 0.6, rayon / 2, 0.02);
    }
}

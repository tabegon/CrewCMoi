package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.cooldown.ConversionsDeTemps;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class CapaciteEffetWither implements CapaciteSurCoup {

    private static final java.util.concurrent.ThreadLocalRandom ALEATOIRE = java.util.concurrent.ThreadLocalRandom.current();

    private final ConfigurationCourante configuration;

    public CapaciteEffetWither(ConfigurationCourante configuration) {
        this.configuration = configuration;
    }

    @Override
    public String identifiant() {
        return "effet_wither";
    }

    @Override
    public void apresUnCoup(EntityDamageByEntityEvent evenement, Player attaquant) {
        if (evenement.getEntity() instanceof LivingEntity cible) {
            if (ALEATOIRE.nextDouble() < 0.10) {
                int dureeEnTicks = (int) ConversionsDeTemps.secondesEnTicks(2);
                cible.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, dureeEnTicks, 1));
            }
        }
    }
}

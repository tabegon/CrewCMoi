package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.cooldown.ConversionsDeTemps;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class CapaciteEffetWither implements CapaciteSurCoup {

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
            ParametresArmes.WitherSword parametres = configuration.parametresDesArmes().witherSword();
            int dureeEnTicks = (int) ConversionsDeTemps.secondesEnTicks(parametres.dureeDuWitherEnSecondes());
            cible.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, dureeEnTicks, parametres.niveauDuWither() - 1));
        }
    }
}

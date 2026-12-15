package fr.crewcmoi.dtplugin.weapon.combat;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class GestionnaireDEtourdissement {

    private static final int AMPLIFICATION_DU_RALENTISSEMENT = 9;

    private final Plugin plugin;
    private final Map<UUID, LivingEntity> etourdis = new ConcurrentHashMap<>();

    public GestionnaireDEtourdissement(Plugin plugin) {
        this.plugin = plugin;
    }

    public void etourdir(LivingEntity cible, long dureeEnTicks) {
        if (etourdis.putIfAbsent(cible.getUniqueId(), cible) == null) {
            immobiliser(cible, dureeEnTicks);
            Bukkit.getScheduler().runTaskLater(plugin, () -> liberer(cible.getUniqueId()), dureeEnTicks);
        }
    }

    public boolean estEtourdi(UUID identifiant) {
        return etourdis.containsKey(identifiant);
    }

    public void libererTout() {
        for (UUID identifiant : new ArrayList<>(etourdis.keySet())) {
            liberer(identifiant);
        }
    }

    private void immobiliser(LivingEntity cible, long dureeEnTicks) {
        if (cible instanceof Mob creature) {
            creature.setAware(false);
        }
        cible.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, (int) dureeEnTicks,
                AMPLIFICATION_DU_RALENTISSEMENT, false, false, false));
    }

    private void liberer(UUID identifiant) {
        LivingEntity cible = etourdis.remove(identifiant);
        if (cible instanceof Mob creature) {
            creature.setAware(true);
        }
    }
}

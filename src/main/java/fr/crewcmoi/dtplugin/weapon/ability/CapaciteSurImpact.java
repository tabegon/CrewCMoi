package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.weapon.combat.InformationsProjectile;
import org.bukkit.event.entity.ProjectileHitEvent;

public interface CapaciteSurImpact extends Capacite {

    void apresUnImpact(ProjectileHitEvent evenement, InformationsProjectile informations);
}

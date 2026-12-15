package fr.crewcmoi.dtplugin.weapon.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface CapaciteSurCoup extends Capacite {

    void apresUnCoup(EntityDamageByEntityEvent evenement, Player attaquant);
}

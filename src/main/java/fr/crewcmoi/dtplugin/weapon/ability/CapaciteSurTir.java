package fr.crewcmoi.dtplugin.weapon.ability;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;

public interface CapaciteSurTir extends Capacite {

    void apresUnTir(EntityShootBowEvent evenement, Player tireur);
}

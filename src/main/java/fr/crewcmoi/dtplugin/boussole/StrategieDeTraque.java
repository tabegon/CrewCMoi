package fr.crewcmoi.dtplugin.boussole;

import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface StrategieDeTraque {

    Optional<Location> trouverLaCible(Player traqueur);
}

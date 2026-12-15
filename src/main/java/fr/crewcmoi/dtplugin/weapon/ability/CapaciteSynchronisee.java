package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import java.util.Optional;
import org.bukkit.entity.Player;

public interface CapaciteSynchronisee extends Capacite {

    void synchroniser(Player joueur, Optional<ArmePossedee> arme);
}

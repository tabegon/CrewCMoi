package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface CapaciteSurMortDuDetenteur extends Capacite {

    void quandLeDetenteurMeurt(Player detenteur, List<ItemStack> objetsLaches, ArmePossedee arme);
}

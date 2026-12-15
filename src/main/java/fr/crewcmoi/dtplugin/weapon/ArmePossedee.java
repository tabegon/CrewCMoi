package fr.crewcmoi.dtplugin.weapon;

import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public record ArmePossedee(Arme arme, UUID instance, ItemStack item, int emplacement) {

    public IdentifiantArme identifiant() {
        return arme.identifiant();
    }
}

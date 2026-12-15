package fr.crewcmoi.dtplugin.weapon.ability;

import java.util.function.DoubleSupplier;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CapaciteDegatsAugmentes implements CapaciteSurCoup {

    private final DoubleSupplier multiplicateur;

    public CapaciteDegatsAugmentes(DoubleSupplier multiplicateur) {
        this.multiplicateur = multiplicateur;
    }

    @Override
    public String identifiant() {
        return "degats_augmentes";
    }

    @Override
    public void apresUnCoup(EntityDamageByEntityEvent evenement, Player attaquant) {
        evenement.setDamage(evenement.getDamage() * multiplicateur.getAsDouble());
    }
}

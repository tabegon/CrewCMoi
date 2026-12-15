package fr.crewcmoi.dtplugin.weapon.combat;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class ApplicateurDeDegats {

    private boolean degatsEnCours;

    public void infliger(LivingEntity cible, double montant, Player source) {
        boolean etatPrecedent = degatsEnCours;
        degatsEnCours = true;
        try {
            cible.damage(montant, source);
        } finally {
            degatsEnCours = etatPrecedent;
        }
    }

    public boolean degatsEnCours() {
        return degatsEnCours;
    }
}

package fr.crewcmoi.dtplugin.weapon.ability;

import org.bukkit.entity.Player;

public interface CapaciteActivable extends Capacite {

    TypeDeDeclencheur declencheur();

    int dureeDuCooldownEnSecondes();

    boolean activer(Player joueur);
}

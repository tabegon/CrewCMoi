package fr.crewcmoi.dtplugin.weapon;

import java.util.Arrays;
import java.util.Optional;

public enum IdentifiantArme {
    LIFESTEAL_SWORD("lifesteal_sword"),
    GOD_SWORD("god_sword"),
    ARC_EXPLOSIF("arc_explosif"),
    TRIDENT_DE_ZEUS("trident_de_zeus"),
    MACE("mace"),
    LAVA_CROSSBOW("lava_crossbow"),
    BATTLE_AXE("battle_axe"),
    FIRE_SWORD("fire_sword"),
    WARDEN_SWORD("warden_sword"),
    WITHER_SWORD("wither_sword"),
    ENDERDRAGON_SWORD("enderdragon_sword"),
    SPEAR("spear");

    private final String cleTechnique;

    IdentifiantArme(String cleTechnique) {
        this.cleTechnique = cleTechnique;
    }

    public String cleTechnique() {
        return cleTechnique;
    }

    public static Optional<IdentifiantArme> depuisCleTechnique(String cle) {
        return Arrays.stream(values())
                .filter(arme -> arme.cleTechnique.equals(cle))
                .findFirst();
    }
}

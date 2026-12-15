package fr.crewcmoi.dtplugin.config;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.List;

public record ParametresArmes(
        LifestealSword lifestealSword,
        GodSword godSword,
        ArcExplosif arcExplosif,
        TridentDeZeus tridentDeZeus,
        Mace mace,
        LavaCrossbow lavaCrossbow,
        BattleAxe battleAxe,
        FireSword fireSword,
        WardenSword wardenSword,
        WitherSword witherSword,
        EnderdragonSword enderdragonSword,
        Spear spear) {

    public List<EffetDemande> effetsPermanentsDe(IdentifiantArme arme) {
        return switch (arme) {
            case LIFESTEAL_SWORD -> List.of(
                    new EffetDemande(TypeDEffet.VITESSE, lifestealSword.niveauDeVitesse()));
            case FIRE_SWORD -> List.of(
                    new EffetDemande(TypeDEffet.RESISTANCE_AU_FEU, fireSword.niveauDeResistanceAuFeu()),
                    new EffetDemande(TypeDEffet.VITESSE, fireSword.niveauDeVitesse()));
            case WITHER_SWORD -> List.of(
                    new EffetDemande(TypeDEffet.FORCE, witherSword.niveauDeForce()),
                    new EffetDemande(TypeDEffet.VITESSE, witherSword.niveauDeVitesse()));
            case ENDERDRAGON_SWORD -> List.of(
                    new EffetDemande(TypeDEffet.FORCE, enderdragonSword.niveauDeForce()));
            default -> List.of();
        };
    }

    public record LifestealSword(int niveauDeVitesse, int coeursSupplementairesMaximum) {
        public LifestealSword {
            Verifications.exigerEntierEntre("weapons.lifesteal_sword.speed-level", niveauDeVitesse, 1, 10);
            Verifications.exigerEntierEntre("weapons.lifesteal_sword.max-extra-hearts", coeursSupplementairesMaximum, 1, 40);
        }
    }

    public record GodSword(int sharpnessInitiale, int sharpnessMaximale, int gainParElimination, int perteALaMort) {
        public GodSword {
            Verifications.exigerEntierEntre("weapons.god_sword.initial-sharpness", sharpnessInitiale, 0, 255);
            Verifications.exigerEntierEntre("weapons.god_sword.max-sharpness", sharpnessMaximale, sharpnessInitiale, 255);
            Verifications.exigerEntierPositif("weapons.god_sword.sharpness-gain-per-kill", gainParElimination);
            Verifications.exigerEntierPositifOuNul("weapons.god_sword.sharpness-loss-on-death", perteALaMort);
        }
    }

    public record ArcExplosif(double degatsDeBase, double degatsParBloc, double degatsMaximum, double rayonDExplosion) {
        public ArcExplosif {
            Verifications.exigerDecimalPositif("weapons.arc_explosif.base-damage", degatsDeBase);
            Verifications.exigerDecimalSuperieurOuEgal("weapons.arc_explosif.damage-per-block", degatsParBloc, 0);
            Verifications.exigerDecimalSuperieurOuEgal("weapons.arc_explosif.max-damage", degatsMaximum, degatsDeBase);
            Verifications.exigerDecimalPositif("weapons.arc_explosif.explosion-radius", rayonDExplosion);
        }
    }

    public record TridentDeZeus(int niveauDeRiptide, double multiplicateurDeDegats, int cooldownDeLancer, double vitesseDeLancer) {
        public TridentDeZeus {
            Verifications.exigerEntierEntre("weapons.trident_de_zeus.riptide-level", niveauDeRiptide, 1, 10);
            Verifications.exigerDecimalSuperieurOuEgal("weapons.trident_de_zeus.damage-multiplier", multiplicateurDeDegats, 1.0);
            Verifications.exigerEntierPositifOuNul("weapons.trident_de_zeus.throw-cooldown", cooldownDeLancer);
            Verifications.exigerDecimalPositif("weapons.trident_de_zeus.throw-speed", vitesseDeLancer);
        }
    }

    public record Mace(int cooldown) {
        public Mace {
            Verifications.exigerEntierPositifOuNul("weapons.mace.cooldown", cooldown);
        }
    }

    public record LavaCrossbow(double rayonDExplosion, double degatsDExplosion, int secondesDeFeu) {
        public LavaCrossbow {
            Verifications.exigerDecimalPositif("weapons.lava_crossbow.explosion-radius", rayonDExplosion);
            Verifications.exigerDecimalPositif("weapons.lava_crossbow.explosion-damage", degatsDExplosion);
            Verifications.exigerEntierPositifOuNul("weapons.lava_crossbow.fire-seconds", secondesDeFeu);
        }
    }

    public record BattleAxe(double dureeDEtourdissementEnSecondes, int cooldown) {
        public BattleAxe {
            Verifications.exigerDecimalPositif("weapons.battle_axe.stun-duration-seconds", dureeDEtourdissementEnSecondes);
            Verifications.exigerEntierPositifOuNul("weapons.battle_axe.cooldown", cooldown);
        }
    }

    public record FireSword(int niveauDeFireAspect, int niveauDeResistanceAuFeu, int niveauDeVitesse) {
        public FireSword {
            Verifications.exigerEntierEntre("weapons.fire_sword.fire-aspect-level", niveauDeFireAspect, 1, 10);
            Verifications.exigerEntierEntre("weapons.fire_sword.fire-resistance-level", niveauDeResistanceAuFeu, 1, 10);
            Verifications.exigerEntierEntre("weapons.fire_sword.speed-level", niveauDeVitesse, 1, 10);
        }
    }

    public record WardenSword(int dureeDInvocationEnSecondes, int cooldownDInvocation, int cooldownDuRayon,
                              double degatsDuRayon, double porteeDuRayon) {
        public WardenSword {
            Verifications.exigerEntierPositif("weapons.warden_sword.warden-duration", dureeDInvocationEnSecondes);
            Verifications.exigerEntierPositifOuNul("weapons.warden_sword.summon-cooldown", cooldownDInvocation);
            Verifications.exigerEntierPositifOuNul("weapons.warden_sword.beam-cooldown", cooldownDuRayon);
            Verifications.exigerDecimalPositif("weapons.warden_sword.beam-damage", degatsDuRayon);
            Verifications.exigerDecimalPositif("weapons.warden_sword.beam-range", porteeDuRayon);
        }
    }

    public record WitherSword(int dureeDuWitherEnSecondes, int niveauDuWither, int niveauDeForce, int niveauDeVitesse,
                              double porteeDesCranes, int cooldownDesCranes) {
        public WitherSword {
            Verifications.exigerEntierPositif("weapons.wither_sword.wither-seconds", dureeDuWitherEnSecondes);
            Verifications.exigerEntierEntre("weapons.wither_sword.wither-level", niveauDuWither, 1, 10);
            Verifications.exigerEntierEntre("weapons.wither_sword.strength-level", niveauDeForce, 1, 10);
            Verifications.exigerEntierEntre("weapons.wither_sword.speed-level", niveauDeVitesse, 1, 10);
            Verifications.exigerDecimalPositif("weapons.wither_sword.skull-range", porteeDesCranes);
            Verifications.exigerEntierPositifOuNul("weapons.wither_sword.skull-cooldown", cooldownDesCranes);
        }
    }

    public record EnderdragonSword(int niveauDeForce, double forceDuDash, int cooldownDuDash, int cooldownDuSouffle,
                                   double degatsDuSouffle, double rayonDuSouffle, int dureeDuSouffleEnSecondes,
                                   double porteeDuSouffle) {
        public EnderdragonSword {
            Verifications.exigerEntierEntre("weapons.enderdragon_sword.strength-level", niveauDeForce, 1, 10);
            Verifications.exigerDecimalPositif("weapons.enderdragon_sword.dash-strength", forceDuDash);
            Verifications.exigerEntierPositifOuNul("weapons.enderdragon_sword.dash-cooldown", cooldownDuDash);
            Verifications.exigerEntierPositifOuNul("weapons.enderdragon_sword.breath-cooldown", cooldownDuSouffle);
            Verifications.exigerDecimalPositif("weapons.enderdragon_sword.breath-damage", degatsDuSouffle);
            Verifications.exigerDecimalPositif("weapons.enderdragon_sword.breath-radius", rayonDuSouffle);
            Verifications.exigerEntierPositif("weapons.enderdragon_sword.breath-duration-seconds", dureeDuSouffleEnSecondes);
            Verifications.exigerDecimalPositif("weapons.enderdragon_sword.breath-range", porteeDuSouffle);
        }
    }

    public record Spear(double multiplicateurDeDegats, int cooldownDuLunge, double forceDuLunge, double degatsDuLunge) {
        public Spear {
            Verifications.exigerDecimalSuperieurOuEgal("weapons.spear.damage-multiplier", multiplicateurDeDegats, 1.0);
            Verifications.exigerEntierPositifOuNul("weapons.spear.lunge-cooldown", cooldownDuLunge);
            Verifications.exigerDecimalPositif("weapons.spear.lunge-strength", forceDuLunge);
            Verifications.exigerDecimalPositif("weapons.spear.lunge-damage", degatsDuLunge);
        }
    }
}

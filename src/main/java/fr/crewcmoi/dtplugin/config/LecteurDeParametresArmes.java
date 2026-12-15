package fr.crewcmoi.dtplugin.config;

public final class LecteurDeParametresArmes {

    public ParametresArmes lire(LectureDeSection armes) {
        return new ParametresArmes(
                lireLifestealSword(armes.sousSection("lifesteal_sword")),
                lireGodSword(armes.sousSection("god_sword")),
                lireArcExplosif(armes.sousSection("arc_explosif")),
                lireTridentDeZeus(armes.sousSection("trident_de_zeus")),
                lireMace(armes.sousSection("mace")),
                lireLavaCrossbow(armes.sousSection("lava_crossbow")),
                lireBattleAxe(armes.sousSection("battle_axe")),
                lireFireSword(armes.sousSection("fire_sword")),
                lireWardenSword(armes.sousSection("warden_sword")),
                lireWitherSword(armes.sousSection("wither_sword")),
                lireEnderdragonSword(armes.sousSection("enderdragon_sword")),
                lireSpear(armes.sousSection("spear")));
    }

    private ParametresArmes.LifestealSword lireLifestealSword(LectureDeSection section) {
        return new ParametresArmes.LifestealSword(
                section.entier("speed-level"),
                section.entier("max-extra-hearts"));
    }

    private ParametresArmes.GodSword lireGodSword(LectureDeSection section) {
        return new ParametresArmes.GodSword(
                section.entier("initial-sharpness"),
                section.entier("max-sharpness"),
                section.entier("sharpness-gain-per-kill"),
                section.entier("sharpness-loss-on-death"));
    }

    private ParametresArmes.ArcExplosif lireArcExplosif(LectureDeSection section) {
        return new ParametresArmes.ArcExplosif(
                section.decimal("base-damage"),
                section.decimal("damage-per-block"),
                section.decimal("max-damage"),
                section.decimal("explosion-radius"));
    }

    private ParametresArmes.TridentDeZeus lireTridentDeZeus(LectureDeSection section) {
        return new ParametresArmes.TridentDeZeus(
                section.entier("riptide-level"),
                section.decimal("damage-multiplier"),
                section.entier("throw-cooldown"),
                section.decimal("throw-speed"));
    }

    private ParametresArmes.Mace lireMace(LectureDeSection section) {
        return new ParametresArmes.Mace(section.entier("cooldown"));
    }

    private ParametresArmes.LavaCrossbow lireLavaCrossbow(LectureDeSection section) {
        return new ParametresArmes.LavaCrossbow(
                section.decimal("explosion-radius"),
                section.decimal("explosion-damage"),
                section.entier("fire-seconds"));
    }

    private ParametresArmes.BattleAxe lireBattleAxe(LectureDeSection section) {
        return new ParametresArmes.BattleAxe(
                section.decimal("stun-duration-seconds"),
                section.entier("cooldown"));
    }

    private ParametresArmes.FireSword lireFireSword(LectureDeSection section) {
        return new ParametresArmes.FireSword(
                section.entier("fire-aspect-level"),
                section.entier("fire-resistance-level"),
                section.entier("speed-level"));
    }

    private ParametresArmes.WardenSword lireWardenSword(LectureDeSection section) {
        return new ParametresArmes.WardenSword(
                section.entier("warden-duration"),
                section.entier("summon-cooldown"),
                section.entier("beam-cooldown"),
                section.decimal("beam-damage"),
                section.decimal("beam-range"));
    }

    private ParametresArmes.WitherSword lireWitherSword(LectureDeSection section) {
        return new ParametresArmes.WitherSword(
                section.entier("wither-seconds"),
                section.entier("wither-level"),
                section.entier("strength-level"),
                section.entier("speed-level"),
                section.decimal("skull-range"),
                section.entier("skull-cooldown"));
    }

    private ParametresArmes.EnderdragonSword lireEnderdragonSword(LectureDeSection section) {
        return new ParametresArmes.EnderdragonSword(
                section.entier("strength-level"),
                section.decimal("dash-strength"),
                section.entier("dash-cooldown"),
                section.entier("breath-cooldown"),
                section.decimal("breath-damage"),
                section.decimal("breath-radius"),
                section.entier("breath-duration-seconds"),
                section.decimal("breath-range"));
    }

    private ParametresArmes.Spear lireSpear(LectureDeSection section) {
        return new ParametresArmes.Spear(
                section.decimal("damage-multiplier"),
                section.entier("lunge-cooldown"),
                section.decimal("lunge-strength"),
                section.decimal("lunge-damage"));
    }
}

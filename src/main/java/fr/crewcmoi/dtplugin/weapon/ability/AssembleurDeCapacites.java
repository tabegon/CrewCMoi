package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.player.BonusDeVie;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.weapon.DonneesDesArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.ExplosionControlee;
import fr.crewcmoi.dtplugin.weapon.combat.GestionnaireDEtourdissement;
import fr.crewcmoi.dtplugin.weapon.combat.ServiceDeRayon;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import org.bukkit.plugin.Plugin;

public final class AssembleurDeCapacites {

    private final Plugin plugin;
    private final ConfigurationCourante configuration;
    private final DonneesDesArmes donnees;
    private final BonusDeVie bonusDeVie;
    private final GestionnaireDeCooldown cooldowns;
    private final NotificateurDeCooldown notificateur;
    private final GestionnaireDeMessages messages;
    private final SuiviDesProjectiles projectiles;
    private final ExplosionControlee explosions;
    private final EffetsVisuels effets;
    private final ServiceDeRayon rayon;
    private final ApplicateurDeDegats applicateur;
    private final FiltreDeCibles filtre;
    private final GestionnaireDEtourdissement etourdissements;
    private final SuiviDesWardens wardens;
    private final AffichageDuCooldown affichage;

    public AssembleurDeCapacites(Plugin plugin, ConfigurationCourante configuration, DonneesDesArmes donnees,
                                 BonusDeVie bonusDeVie, GestionnaireDeCooldown cooldowns,
                                 NotificateurDeCooldown notificateur, GestionnaireDeMessages messages,
                                 SuiviDesProjectiles projectiles, ExplosionControlee explosions, EffetsVisuels effets,
                                 ServiceDeRayon rayon, ApplicateurDeDegats applicateur, FiltreDeCibles filtre,
                                 GestionnaireDEtourdissement etourdissements, SuiviDesWardens wardens,
                                 AffichageDuCooldown affichage) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.donnees = donnees;
        this.bonusDeVie = bonusDeVie;
        this.cooldowns = cooldowns;
        this.notificateur = notificateur;
        this.messages = messages;
        this.projectiles = projectiles;
        this.explosions = explosions;
        this.effets = effets;
        this.rayon = rayon;
        this.applicateur = applicateur;
        this.filtre = filtre;
        this.etourdissements = etourdissements;
        this.wardens = wardens;
        this.affichage = affichage;
    }

    public RegistreDesCapacites assembler() {
        RegistreDesCapacites registre = new RegistreDesCapacites();
        assemblerLesArmesDeProgression(registre);
        assemblerLesArmesADistance(registre);
        assemblerLesArmesDeMelee(registre);
        assemblerLesArmesAMouvement(registre);
        return registre;
    }

    private void assemblerLesArmesDeProgression(RegistreDesCapacites registre) {
        registre.enregistrer(IdentifiantArme.LIFESTEAL_SWORD, new CapaciteVolDeCoeur(configuration, donnees, bonusDeVie));
        registre.enregistrer(IdentifiantArme.GOD_SWORD, new CapaciteSharpnessEvolutive(configuration, donnees));
    }

    private void assemblerLesArmesADistance(RegistreDesCapacites registre) {
        registre.enregistrer(IdentifiantArme.ARC_EXPLOSIF, new CapaciteFlecheExplosive(configuration, projectiles, explosions));
        registre.enregistrer(IdentifiantArme.LAVA_CROSSBOW, new CapaciteImpactDeLave(configuration, projectiles, explosions, effets));
        registre.enregistrer(IdentifiantArme.TRIDENT_DE_ZEUS, new CapaciteLancerDeTrident(configuration, projectiles, effets));
        registre.enregistrer(IdentifiantArme.TRIDENT_DE_ZEUS, new CapaciteDegatsAugmentes(
                () -> configuration.parametresDesArmes().tridentDeZeus().multiplicateurDeDegats()));
        registre.enregistrer(IdentifiantArme.WITHER_SWORD, new CapaciteCranesDeWither(configuration, projectiles, effets));
    }

    private void assemblerLesArmesDeMelee(RegistreDesCapacites registre) {
        registre.enregistrer(IdentifiantArme.MACE, new CapaciteCoupEcrasant(configuration, cooldowns, notificateur, messages, affichage));
        registre.enregistrer(IdentifiantArme.BATTLE_AXE,
                new CapaciteEtourdissement(configuration, cooldowns, notificateur, messages, etourdissements, affichage));
        registre.enregistrer(IdentifiantArme.WITHER_SWORD, new CapaciteEffetWither(configuration));
        registre.enregistrer(IdentifiantArme.SPEAR, new CapaciteDegatsAugmentes(
                () -> configuration.parametresDesArmes().spear().multiplicateurDeDegats()));
    }

    private void assemblerLesArmesAMouvement(RegistreDesCapacites registre) {
        registre.enregistrer(IdentifiantArme.WARDEN_SWORD, new CapaciteInvocationDeWarden(configuration, wardens, filtre, effets));
        registre.enregistrer(IdentifiantArme.WARDEN_SWORD, new CapaciteRayonDuWarden(configuration, rayon, filtre, applicateur, effets));
        registre.enregistrer(IdentifiantArme.ENDERDRAGON_SWORD, new CapaciteDashDuDragon(configuration, effets));
        registre.enregistrer(IdentifiantArme.ENDERDRAGON_SWORD,
                new CapaciteSouffleDuDragon(plugin, configuration, rayon, filtre, applicateur, effets));
        registre.enregistrer(IdentifiantArme.SPEAR, new CapaciteLunge(configuration, filtre, applicateur, effets));
    }
}

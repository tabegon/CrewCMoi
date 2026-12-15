package fr.crewcmoi.dtplugin;

import fr.crewcmoi.dtplugin.boussole.GestionnaireDeTraque;
import fr.crewcmoi.dtplugin.command.CommandeDTPlugin;
import fr.crewcmoi.dtplugin.command.CommandeDTPluginAdmin;
import fr.crewcmoi.dtplugin.command.CommandeTrust;
import fr.crewcmoi.dtplugin.config.ChargeurDeConfiguration;
import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ErreurDeConfiguration;
import fr.crewcmoi.dtplugin.cooldown.AffichageDuCooldown;
import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.cooldown.NotificateurDeCooldown;
import fr.crewcmoi.dtplugin.craft.AnalyseurDeTetes;
import fr.crewcmoi.dtplugin.craft.DistributeurDArmes;
import fr.crewcmoi.dtplugin.craft.GestionnaireDeCrafts;
import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import fr.crewcmoi.dtplugin.craft.ServiceDeCraft;
import fr.crewcmoi.dtplugin.craft.ValidateurDeCraft;
import fr.crewcmoi.dtplugin.evenement.GestionnaireEvenement;
import fr.crewcmoi.dtplugin.listener.CombatDesArmesListener;
import fr.crewcmoi.dtplugin.listener.ConnexionListener;
import fr.crewcmoi.dtplugin.listener.CraftListener;
import fr.crewcmoi.dtplugin.listener.EtourdissementListener;
import fr.crewcmoi.dtplugin.listener.InteractionDesArmesListener;
import fr.crewcmoi.dtplugin.listener.InvocationsListener;
import fr.crewcmoi.dtplugin.listener.InventaireListener;
import fr.crewcmoi.dtplugin.listener.MortDesJoueursListener;
import fr.crewcmoi.dtplugin.listener.EnchantementsDesArmesListener;
import fr.crewcmoi.dtplugin.listener.MaceMissListener;
import fr.crewcmoi.dtplugin.listener.MeuleListener;
import fr.crewcmoi.dtplugin.listener.ObjetsAuSolListener;
import fr.crewcmoi.dtplugin.listener.ProjectilesDesArmesListener;
import fr.crewcmoi.dtplugin.listener.PvpListener;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.persistence.ConnexionSqlite;
import fr.crewcmoi.dtplugin.persistence.DepotDeLEvenement;
import fr.crewcmoi.dtplugin.persistence.DepotDesCrafts;
import fr.crewcmoi.dtplugin.persistence.DepotDesDonneesDArmes;
import fr.crewcmoi.dtplugin.persistence.ErreurDeStockage;
import fr.crewcmoi.dtplugin.persistence.ExecuteurDEcriture;
import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.player.BonusDeVie;
import fr.crewcmoi.dtplugin.player.ControleDeDuplication;
import fr.crewcmoi.dtplugin.player.EffetsPermanents;
import fr.crewcmoi.dtplugin.player.GestionnaireDeTetes;
import fr.crewcmoi.dtplugin.player.SuiviDesDetenteurs;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.pvp.GestionnairePvp;
import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import fr.crewcmoi.dtplugin.weapon.DonneesDesArmes;
import fr.crewcmoi.dtplugin.weapon.FabriqueDItemsDArmes;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import fr.crewcmoi.dtplugin.weapon.ability.ActivateurDeCapacites;
import fr.crewcmoi.dtplugin.weapon.ability.AssembleurDeCapacites;
import fr.crewcmoi.dtplugin.weapon.ability.RegistreDesCapacites;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.ExplosionControlee;
import fr.crewcmoi.dtplugin.weapon.combat.GestionnaireDEtourdissement;
import fr.crewcmoi.dtplugin.weapon.combat.ServiceDeRayon;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesProjectiles;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class DTPlugin extends JavaPlugin {

    private static final long DELAI_INITIAL_EN_TICKS = 20L;
    private static final long INTERVALLE_DE_PURGE_DES_COOLDOWNS_EN_TICKS = 1200L;

    private ChargeurDeConfiguration chargeur;
    private ConfigurationCourante configuration;
    private ConnexionSqlite connexion;
    private ExecuteurDEcriture ecriture;
    private GestionnaireDeMessages messages;
    private GestionnaireDeCooldown cooldowns;
    private DepotDeLEvenement depotDeLEvenement;
    private RegistreDesCrafts registreDesCrafts;
    private DonneesDesArmes donnees;
    private GestionnaireEvenement evenement;
    private GestionnairePvp pvp;
    private GestionnaireDeConfiance confiance;
    private SuiviDesWardens wardens;
    private GestionnaireDEtourdissement etourdissements;
    private SuiviDesProjectiles projectiles;
    private ApplicateurDeDegats applicateur;
    private RegistreDesCapacites capacites;
    private ActivateurDeCapacites activateur;
    private MarqueurDArme marqueur;
    private GestionnaireArmes gestionnaireArmes;
    private ArmesDuJoueur armesDuJoueur;
    private EffetsPermanents effetsPermanents;
    private SuiviDesDetenteurs suivi;
    private GestionnaireDeCrafts gestionnaireDeCrafts;
    private ServiceDeCraft serviceDeCraft;
    private DistributeurDArmes distributeur;
    private GestionnaireDeTraque traqueur;
    private GestionnaireDeTetes gestionnaireDeTetes;

    @Override
    public void onEnable() {
        boolean pret = chargerLaConfiguration() && ouvrirLaBaseDeDonnees();
        if (pret) {
            demarrerLePlugin();
        } else {
            desactiverLePlugin();
        }
    }

    @Override
    public void onDisable() {
        congedierLesInvocationsEtLesEtourdissements();
        retirerLesRecettes();
        fermerLaPersistance();
    }

    private boolean chargerLaConfiguration() {
        getDataFolder().mkdirs();
        chargeur = new ChargeurDeConfiguration(this);
        chargeur.copierLesFichiersParDefautSiAbsents();
        try {
            configuration = new ConfigurationCourante(chargeur.charger());
            return true;
        } catch (ErreurDeConfiguration erreur) {
            getLogger().log(Level.SEVERE, "Erreur de configuration : " + erreur.getMessage(), erreur);
            return false;
        }
    }

    private boolean ouvrirLaBaseDeDonnees() {
        ecriture = new ExecuteurDEcriture(getLogger());
        try {
            String nomDuFichier = configuration.parametres().persistance().nomDuFichier();
            connexion = new ConnexionSqlite(getDataFolder().toPath().resolve(nomDuFichier));
            return true;
        } catch (ErreurDeStockage erreur) {
            getLogger().log(Level.SEVERE, "Base de données inaccessible : " + erreur.getMessage(), erreur);
            return false;
        }
    }

    private void demarrerLePlugin() {
        creerLesServicesDeBase();
        if (chargerLesDonneesPersistantes()) {
            creerLesServicesDeCombat();
            creerLesServicesDeSuivi();
            traqueur = new GestionnaireDeTraque(this, armesDuJoueur, confiance);
            traqueur.demarrer();
            creerLesServicesDeCraft();
            gestionnaireDeCrafts.enregistrerLesRecettes();
            enregistrerLesListeners();
            enregistrerLaCommande();
            demarrerLesTaches();
            getLogger().info("DT-Plugin " + getPluginMeta().getVersion() + " activé");
        } else {
            desactiverLePlugin();
        }
    }

    private void creerLesServicesDeBase() {
        depotDeLEvenement = new DepotDeLEvenement(connexion);
        messages = new GestionnaireDeMessages(configuration);
        cooldowns = new GestionnaireDeCooldown(System::currentTimeMillis);
        registreDesCrafts = new RegistreDesCrafts(new DepotDesCrafts(connexion), ecriture, getLogger());
        donnees = new DonneesDesArmes(new DepotDesDonneesDArmes(connexion), ecriture);
        evenement = new GestionnaireEvenement(depotDeLEvenement, configuration, System::currentTimeMillis);
        pvp = new GestionnairePvp(this, evenement, messages, depotDeLEvenement, ecriture);
        confiance = new GestionnaireDeConfiance(this);
        gestionnaireDeTetes = new GestionnaireDeTetes(this);
        wardens = new SuiviDesWardens(this);
        etourdissements = new GestionnaireDEtourdissement(this);
        projectiles = new SuiviDesProjectiles(this);
    }

    private boolean chargerLesDonneesPersistantes() {
        try {
            registreDesCrafts.chargerDepuisLeStockage();
            donnees.chargerDepuisLeDepot();
            evenement.chargerDepuisLeDepot();
            pvp.chargerDepuisLeDepot();
            return true;
        } catch (ErreurDeStockage | NumberFormatException erreur) {
            getLogger().log(Level.SEVERE, "Lecture des données sauvegardées impossible : " + erreur.getMessage(), erreur);
            return false;
        }
    }

    private void creerLesServicesDeCombat() {
        applicateur = new ApplicateurDeDegats();
        FiltreDeCibles filtre = new FiltreDeCibles(pvp, wardens, confiance);
        EffetsVisuels effets = new EffetsVisuels();
        ExplosionControlee explosions = new ExplosionControlee(filtre, applicateur, effets);
        NotificateurDeCooldown notificateur = new NotificateurDeCooldown(cooldowns, messages);
        AffichageDuCooldown affichage = new AffichageDuCooldown(this);
        AssembleurDeCapacites assembleur = new AssembleurDeCapacites(this, configuration, donnees, new BonusDeVie(this),
                cooldowns, notificateur, messages, projectiles, explosions, effets, new ServiceDeRayon(), applicateur,
                filtre, etourdissements, wardens, affichage);
        capacites = assembleur.assembler();
        activateur = new ActivateurDeCapacites(capacites, cooldowns, notificateur, messages, affichage);
    }

    private void creerLesServicesDeSuivi() {
        marqueur = new MarqueurDArme(this);
        gestionnaireArmes = new GestionnaireArmes(configuration, marqueur, registreDesCrafts);
        armesDuJoueur = new ArmesDuJoueur(gestionnaireArmes);
        effetsPermanents = new EffetsPermanents(configuration);
        ControleDeDuplication controle = new ControleDeDuplication(armesDuJoueur, registreDesCrafts, messages, getLogger());
        suivi = new SuiviDesDetenteurs(this, armesDuJoueur, registreDesCrafts, effetsPermanents, capacites, controle);
    }

    private void creerLesServicesDeCraft() {
        FabriqueDItemsDArmes fabrique = new FabriqueDItemsDArmes(configuration, marqueur);
        gestionnaireDeCrafts = new GestionnaireDeCrafts(this, configuration, fabrique);
        ValidateurDeCraft validateur = new ValidateurDeCraft(configuration, registreDesCrafts, marqueur);
        serviceDeCraft = new ServiceDeCraft(configuration, registreDesCrafts, validateur, fabrique, marqueur,
                new AnalyseurDeTetes(this), messages, getLogger());
        distributeur = new DistributeurDArmes(configuration, registreDesCrafts, fabrique, getLogger());
    }

    private void enregistrerLesListeners() {
        enregistrer(new InteractionDesArmesListener(armesDuJoueur, gestionnaireArmes, activateur, messages));
        enregistrer(new MeuleListener(marqueur));
        enregistrer(gestionnaireDeTetes);
        enregistrer(new EnchantementsDesArmesListener(marqueur));
        enregistrer(new MaceMissListener(this, configuration, armesDuJoueur, cooldowns,
                new NotificateurDeCooldown(cooldowns, messages), messages, new AffichageDuCooldown(this)));
        enregistrer(new CombatDesArmesListener(armesDuJoueur, capacites, applicateur, confiance));
        enregistrer(new ProjectilesDesArmesListener(gestionnaireArmes, capacites, projectiles, confiance));
        enregistrer(new CraftListener(gestionnaireDeCrafts, serviceDeCraft));
        enregistrer(new MortDesJoueursListener(armesDuJoueur, gestionnaireArmes, capacites, registreDesCrafts));
        enregistrer(new ConnexionListener(suivi, effetsPermanents));
        enregistrer(new InventaireListener(suivi, marqueur));
        enregistrer(new ObjetsAuSolListener(gestionnaireArmes));
        enregistrer(new PvpListener(pvp, messages, cooldowns, confiance));
        enregistrer(new EtourdissementListener(etourdissements));
        enregistrer(new InvocationsListener(wardens, pvp));
    }

    private void enregistrer(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    private void enregistrerLaCommande() {
        PluginCommand commande = getCommand("dtplugin");
        CommandeDTPlugin executeur = new CommandeDTPlugin(configuration, chargeur, messages, evenement,
                registreDesCrafts, gestionnaireDeCrafts, distributeur, getLogger());
        commande.setExecutor(executeur);
        commande.setTabCompleter(executeur);
        PluginCommand commandeAdmin = getCommand("dtpluginadmin");
        CommandeDTPluginAdmin executeurAdmin = new CommandeDTPluginAdmin(distributeur, pvp, cooldowns);
        commandeAdmin.setExecutor(executeurAdmin);
        commandeAdmin.setTabCompleter(executeurAdmin);
        PluginCommand commandeTrust = getCommand("trust");
        CommandeTrust executeurTrust = new CommandeTrust(confiance);
        commandeTrust.setExecutor(executeurTrust);
        commandeTrust.setTabCompleter(executeurTrust);
    }

    private void demarrerLesTaches() {
        long intervalle = configuration.parametres().suivi().intervalleEnTicks();
        Bukkit.getScheduler().runTaskTimer(this, suivi::actualiserTousLesJoueurs, DELAI_INITIAL_EN_TICKS, intervalle);
        Bukkit.getScheduler().runTaskTimer(this, cooldowns::purgerLesCooldownsTermines,
                INTERVALLE_DE_PURGE_DES_COOLDOWNS_EN_TICKS, INTERVALLE_DE_PURGE_DES_COOLDOWNS_EN_TICKS);
        projectiles.demarrerLaSurveillance();
        pvp.demarrerLaSurveillance();
    }

    private void desactiverLePlugin() {
        getServer().getPluginManager().disablePlugin(this);
    }

    private void congedierLesInvocationsEtLesEtourdissements() {
        if (wardens != null) {
            wardens.congedierTout();
        }
        if (etourdissements != null) {
            etourdissements.libererTout();
        }
    }

    private void retirerLesRecettes() {
        if (gestionnaireDeCrafts != null) {
            gestionnaireDeCrafts.retirerLesRecettes();
        }
        if (traqueur != null) {
            traqueur.arreter();
        }
    }

    private void fermerLaPersistance() {
        if (ecriture != null) {
            ecriture.arreterEnAttendantLesEcrituresEnCours();
        }
        if (connexion != null) {
            connexion.close();
        }
    }
}

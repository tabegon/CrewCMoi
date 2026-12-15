package fr.crewcmoi.dtplugin.command;

import fr.crewcmoi.dtplugin.config.ChargeurDeConfiguration;
import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ErreurDeConfiguration;
import fr.crewcmoi.dtplugin.craft.DistributeurDArmes;
import fr.crewcmoi.dtplugin.craft.GestionnaireDeCrafts;
import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import fr.crewcmoi.dtplugin.craft.ResultatDeDistribution;
import fr.crewcmoi.dtplugin.evenement.ChronometreDEvenement;
import fr.crewcmoi.dtplugin.evenement.GestionnaireEvenement;
import fr.crewcmoi.dtplugin.evenement.PhaseEvenement;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.FormateurDeDuree;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.persistence.ErreurDeStockage;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class CommandeDTPlugin implements CommandExecutor, TabCompleter {

    private static final String PERMISSION_ADMINISTRATEUR = "dtplugin.admin";
    private static final List<String> SOUS_COMMANDES = List.of("help", "reload", "status", "start", "give");

    private final ConfigurationCourante configuration;
    private final ChargeurDeConfiguration chargeur;
    private final GestionnaireDeMessages messages;
    private final GestionnaireEvenement evenement;
    private final RegistreDesCrafts registre;
    private final GestionnaireDeCrafts gestionnaireDeCrafts;
    private final DistributeurDArmes distributeur;
    private final Logger journal;

    public CommandeDTPlugin(ConfigurationCourante configuration, ChargeurDeConfiguration chargeur,
                            GestionnaireDeMessages messages, GestionnaireEvenement evenement, RegistreDesCrafts registre,
                            GestionnaireDeCrafts gestionnaireDeCrafts, DistributeurDArmes distributeur, Logger journal) {
        this.configuration = configuration;
        this.chargeur = chargeur;
        this.messages = messages;
        this.evenement = evenement;
        this.registre = registre;
        this.gestionnaireDeCrafts = gestionnaireDeCrafts;
        this.distributeur = distributeur;
        this.journal = journal;
    }

    @Override
    public boolean onCommand(CommandSender expediteur, Command commande, String etiquette, String[] arguments) {
        if (expediteur.hasPermission(PERMISSION_ADMINISTRATEUR)) {
            orienterVersLaSousCommande(expediteur, arguments);
        } else {
            messages.envoyer(expediteur, CleDeMessage.PERMISSION_INSUFFISANTE);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender expediteur, Command commande, String alias, String[] arguments) {
        if (expediteur.hasPermission(PERMISSION_ADMINISTRATEUR)) {
            return proposerLesCompletions(arguments);
        }
        return List.of();
    }

    private List<String> proposerLesCompletions(String[] arguments) {
        if (arguments.length == 1) {
            return filtrerParDebut(SOUS_COMMANDES, arguments[0]);
        }
        boolean sousCommandeGive = arguments.length >= 2 && arguments[0].equalsIgnoreCase("give");
        if (sousCommandeGive && arguments.length == 2) {
            List<String> choix = new ArrayList<>(nomsDesArmesProposees());
            choix.add("ingredients");
            return filtrerParDebut(choix, arguments[1]);
        }
        if (sousCommandeGive && arguments.length == 3) {
            return filtrerParDebut(nomsDesJoueursEnLigne(), arguments[2]);
        }
        return List.of();
    }

    private List<String> filtrerParDebut(List<String> propositions, String debut) {
        String debutEnMinuscules = debut.toLowerCase(Locale.ROOT);
        return propositions.stream()
                .filter(proposition -> proposition.toLowerCase(Locale.ROOT).startsWith(debutEnMinuscules))
                .toList();
    }

    private List<String> nomsDesArmesProposees() {
        List<String> noms = new ArrayList<>();
        noms.add("all");
        for (IdentifiantArme arme : IdentifiantArme.values()) {
            noms.add(arme.cleTechnique());
        }
        return noms;
    }

    private List<String> nomsDesJoueursEnLigne() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }

    private void orienterVersLaSousCommande(CommandSender expediteur, String[] arguments) {
        String sousCommande = arguments.length == 0 ? "help" : arguments[0].toLowerCase(Locale.ROOT);
        switch (sousCommande) {
            case "help" -> afficherLAide(expediteur);
            case "reload" -> recharger(expediteur);
            case "status" -> afficherLeStatut(expediteur);
            case "start" -> demarrerLEvenement(expediteur);
            case "give" -> donnerLesArmes(expediteur, arguments);
            default -> messages.envoyer(expediteur, CleDeMessage.COMMANDE_INCONNUE);
        }
    }

    private void afficherLAide(CommandSender expediteur) {
        messages.envoyer(expediteur, CleDeMessage.AIDE_TITRE);
        messages.envoyer(expediteur, CleDeMessage.AIDE_HELP);
        messages.envoyer(expediteur, CleDeMessage.AIDE_RELOAD);
        messages.envoyer(expediteur, CleDeMessage.AIDE_STATUS);
        messages.envoyer(expediteur, CleDeMessage.AIDE_START);
        messages.envoyer(expediteur, CleDeMessage.AIDE_GIVE);
    }

    private void recharger(CommandSender expediteur) {
        try {
            configuration.remplacer(chargeur.charger());
            gestionnaireDeCrafts.enregistrerLesRecettes();
            messages.envoyer(expediteur, CleDeMessage.RELOAD_REUSSI);
        } catch (ErreurDeConfiguration erreur) {
            journal.log(Level.WARNING, "Rechargement refusé, l'ancienne configuration reste active", erreur);
            messages.envoyer(expediteur, CleDeMessage.CONFIGURATION_ERREUR,
                    Map.of("erreur", messages.echapper(erreur.getMessage())));
        }
    }

    private void demarrerLEvenement(CommandSender expediteur) {
        try {
            if (evenement.demarrer()) {
                messages.diffuser(CleDeMessage.EVENEMENT_DEMARRE, Map.of());
            } else {
                messages.envoyer(expediteur, CleDeMessage.EVENEMENT_DEJA_DEMARRE);
            }
        } catch (ErreurDeStockage erreur) {
            journal.log(Level.SEVERE, "Impossible d'enregistrer l'heure de départ de l'événement", erreur);
            messages.envoyer(expediteur, CleDeMessage.EVENEMENT_ERREUR_DE_SAUVEGARDE);
        }
    }

    private void donnerLesArmes(CommandSender expediteur, String[] arguments) {
        if (arguments.length >= 2 && arguments[1].equalsIgnoreCase("ingredients")) {
            Optional<Player> destinataire = trouverLeDestinataire(expediteur, arguments);
            if (destinataire.isEmpty()) {
                messages.envoyer(expediteur, CleDeMessage.DON_JOUEUR_INTROUVABLE);
            } else {
                donnerTousLesIngredients(expediteur, destinataire.get());
            }
            return;
        }
        Optional<List<IdentifiantArme>> armes = trouverLesArmesDemandees(arguments);
        Optional<Player> destinataire = trouverLeDestinataire(expediteur, arguments);
        if (armes.isEmpty()) {
            messages.envoyer(expediteur, CleDeMessage.DON_ARME_INCONNUE);
        } else if (destinataire.isEmpty()) {
            messages.envoyer(expediteur, CleDeMessage.DON_JOUEUR_INTROUVABLE);
        } else {
            for (IdentifiantArme arme : armes.get()) {
                distribuerEtInformer(expediteur, arme, destinataire.get());
            }
        }
    }


    /**
     * Donne une réserve de chaque ingrédient utilisé par les recettes configurées.
     * Les quantités sont calculées à partir des formes réelles des crafts.
     */
    private void donnerTousLesIngredients(CommandSender expediteur, Player destinataire) {
        Map<Material, Integer> quantites = new HashMap<>();
        configuration.recettes().values().forEach(recette ->
                recette.quantites().forEach((materiau, quantite) ->
                        quantites.merge(materiau, quantite, Integer::sum)));

        int objetsDistribues = 0;
        for (Map.Entry<Material, Integer> entree : quantites.entrySet()) {
            Material materiau = entree.getKey();
            int restant = entree.getValue();
            while (restant > 0) {
                int pile = Math.min(restant, materiau.getMaxStackSize());
                ItemStack objet = new ItemStack(materiau, pile);
                Map<Integer, ItemStack> surplus = destinataire.getInventory().addItem(objet);
                surplus.values().forEach(item ->
                        destinataire.getWorld().dropItemNaturally(destinataire.getLocation(), item));
                objetsDistribues += pile;
                restant -= pile;
            }
        }
        messages.envoyer(expediteur, CleDeMessage.DON_INGREDIENTS_REUSSIS, Map.of(
                "joueur", destinataire.getName(),
                "nombre", String.valueOf(objetsDistribues)));
    }

    private Optional<List<IdentifiantArme>> trouverLesArmesDemandees(String[] arguments) {
        if (arguments.length >= 2 && arguments[1].equalsIgnoreCase("all")) {
            return Optional.of(List.of(IdentifiantArme.values()));
        }
        if (arguments.length >= 2) {
            return IdentifiantArme.depuisCleTechnique(arguments[1].toLowerCase(Locale.ROOT))
                    .map(arme -> List.of(arme));
        }
        return Optional.empty();
    }

    private Optional<Player> trouverLeDestinataire(CommandSender expediteur, String[] arguments) {
        if (arguments.length >= 3) {
            return Optional.ofNullable(Bukkit.getPlayerExact(arguments[2]));
        }
        if (expediteur instanceof Player joueur) {
            return Optional.of(joueur);
        }
        return Optional.empty();
    }

    private void distribuerEtInformer(CommandSender expediteur, IdentifiantArme arme, Player destinataire) {
        ResultatDeDistribution resultat = distributeur.distribuer(arme, destinataire, expediteur.getName());
        messages.envoyer(expediteur, messageDuDon(resultat), Map.of(
                "arme", configuration.arme(arme).nom() + "<reset>",
                "joueur", destinataire.getName()));
    }

    private CleDeMessage messageDuDon(ResultatDeDistribution resultat) {
        return switch (resultat) {
            case DISTRIBUEE -> CleDeMessage.DON_REUSSI;
            case DEJA_FABRIQUEE -> CleDeMessage.DON_DEJA_FABRIQUEE;
            case INVENTAIRE_PLEIN -> CleDeMessage.DON_INVENTAIRE_PLEIN;
            case ERREUR_DE_SAUVEGARDE -> CleDeMessage.DON_ERREUR_DE_SAUVEGARDE;
        };
    }

    private void afficherLeStatut(CommandSender expediteur) {
        ChronometreDEvenement chronometre = evenement.chronometre();
        long maintenant = evenement.maintenantEnMillis();
        messages.envoyer(expediteur, CleDeMessage.STATUS_TITRE);
        afficherLEtatDeLEvenement(expediteur, chronometre, maintenant);
        afficherLesArmes(expediteur);
    }

    private void afficherLEtatDeLEvenement(CommandSender expediteur, ChronometreDEvenement chronometre, long maintenant) {
        CleDeMessage etatDuPvp = chronometre.pvpEstActif(maintenant) ? CleDeMessage.PVP_ETAT_ACTIF : CleDeMessage.PVP_ETAT_INACTIF;
        messages.envoyer(expediteur, CleDeMessage.STATUS_EVENEMENT,
                Map.of("phase", libelleDeLaPhase(chronometre.phase(maintenant))));
        messages.envoyer(expediteur, CleDeMessage.STATUS_PVP,
                Map.of("etat", messages.composerEnTexte(etatDuPvp)));
        messages.envoyer(expediteur, CleDeMessage.STATUS_TEMPS_AVANT_PVP,
                Map.of("temps", FormateurDeDuree.formater(chronometre.secondesAvantLePvp(maintenant))));
        messages.envoyer(expediteur, CleDeMessage.STATUS_TEMPS_AVANT_FIN,
                Map.of("temps", FormateurDeDuree.formater(chronometre.secondesAvantLaFin(maintenant))));
    }

    private void afficherLesArmes(CommandSender expediteur) {
        String disponibles = registre.armesEncoreDisponibles().stream()
                .map(arme -> configuration.arme(arme).nom() + "<reset>")
                .collect(Collectors.joining(", "));
        messages.envoyer(expediteur, CleDeMessage.STATUS_ARMES_CRAFTEES, Map.of(
                "nombre", String.valueOf(registre.nombreDArmesFabriquees()),
                "total", String.valueOf(IdentifiantArme.values().length)));
        messages.envoyer(expediteur, CleDeMessage.STATUS_ARMES_DISPONIBLES, Map.of("armes", disponibles));
    }

    private String libelleDeLaPhase(PhaseEvenement phase) {
        CleDeMessage cle = switch (phase) {
            case NON_DEMARRE -> CleDeMessage.PHASE_NON_DEMARRE;
            case PVP_DESACTIVE -> CleDeMessage.PHASE_PVP_DESACTIVE;
            case PVP_ACTIF -> CleDeMessage.PHASE_PVP_ACTIF;
            case TERMINE -> CleDeMessage.PHASE_TERMINE;
        };
        return messages.composerEnTexte(cle);
    }
}

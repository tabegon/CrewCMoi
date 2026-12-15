package fr.crewcmoi.dtplugin.command;

import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.craft.DistributeurDArmes;
import fr.crewcmoi.dtplugin.craft.ResultatDeDistribution;
import fr.crewcmoi.dtplugin.pvp.GestionnairePvp;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class CommandeDTPluginAdmin implements CommandExecutor, TabCompleter {

    private static final String PERMISSION = "dtplugin.admin";
    private final DistributeurDArmes distributeur;
    private final GestionnairePvp pvp;
    private final GestionnaireDeCooldown cooldowns;

    public CommandeDTPluginAdmin(DistributeurDArmes distributeur, GestionnairePvp pvp,
                                 GestionnaireDeCooldown cooldowns) {
        this.distributeur = distributeur;
        this.pvp = pvp;
        this.cooldowns = cooldowns;
    }

    @Override
    public boolean onCommand(CommandSender expediteur, Command commande, String etiquette, String[] arguments) {
        if (!expediteur.hasPermission(PERMISSION)) {
            expediteur.sendMessage("§cVous n'avez pas la permission.");
            return true;
        }
        if (arguments.length == 0) {
            afficherAide(expediteur);
            return true;
        }
        switch (arguments[0].toLowerCase(Locale.ROOT)) {
            case "give" -> donner(expediteur, arguments);
            case "giveall" -> donnerATous(expediteur, arguments);
            case "pvp" -> gererLePvp(expediteur, arguments);
            case "cooldown" -> gererLesCooldowns(expediteur, arguments);
            case "reload" -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "dtplugin reload");
            case "status" -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "dtplugin status");
            default -> afficherAide(expediteur);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender expediteur, Command commande, String alias, String[] arguments) {
        if (!expediteur.hasPermission(PERMISSION)) return List.of();
        if (arguments.length == 1) return filtrer(List.of("give", "giveall", "pvp", "cooldown", "reload", "status"), arguments[0]);
        if (arguments[0].equalsIgnoreCase("give") && arguments.length == 2)
            return filtrer(nomsDesArmes(), arguments[1]);
        if (arguments[0].equalsIgnoreCase("give") && arguments.length == 3)
            return filtrer(nomsDesJoueurs(), arguments[2]);
        if (arguments[0].equalsIgnoreCase("giveall") && arguments.length == 2)
            return filtrer(nomsDesArmes(), arguments[1]);
        if (arguments[0].equalsIgnoreCase("pvp")) {
            if (arguments.length == 2) return filtrer(java.util.stream.Stream.concat(java.util.stream.Stream.of("list"), nomsDesJoueurs().stream()).toList(), arguments[1]);
            if (arguments.length == 3) return filtrer(List.of("on", "off", "toggle", "default", "list"), arguments[2]);
        }
        if (arguments[0].equalsIgnoreCase("cooldown")) {
            if (arguments.length == 2) return filtrer(List.of("reset", "resetall"), arguments[1]);
            if (arguments.length == 3 && arguments[1].equalsIgnoreCase("reset"))
                return filtrer(nomsDesJoueurs(), arguments[2]);
        }
        return List.of();
    }

    private void donner(CommandSender expediteur, String[] arguments) {
        if (arguments.length < 2) { expediteur.sendMessage("§c/dtpluginadmin give <arme> [joueur]"); return; }
        Player cible = arguments.length >= 3 ? Bukkit.getPlayerExact(arguments[2])
                : expediteur instanceof Player joueur ? joueur : null;
        if (cible == null) { expediteur.sendMessage("§cJoueur invalide."); return; }
        if (arguments[1].equalsIgnoreCase("all")) {
            for (IdentifiantArme identifiant : IdentifiantArme.values()) {
                distributeur.distribuerForce(identifiant, cible, expediteur.getName());
            }
            expediteur.sendMessage("§aToutes les armes ont été données à " + cible.getName() + ".");
            return;
        }
        IdentifiantArme arme = IdentifiantArme.depuisCleTechnique(arguments[1].toLowerCase(Locale.ROOT)).orElse(null);
        if (arme == null) { expediteur.sendMessage("§cArme inconnue."); return; }
        ResultatDeDistribution resultat = distributeur.distribuerForce(arme, cible, expediteur.getName());
        expediteur.sendMessage(resultat == ResultatDeDistribution.DISTRIBUEE
                ? "§a" + arme.cleTechnique() + " donnée à " + cible.getName() + "."
                : "§cDistribution impossible : " + resultat.name());
    }

    private void donnerATous(CommandSender expediteur, String[] arguments) {
        if (arguments.length < 2) { expediteur.sendMessage("§c/dtpluginadmin giveall <arme>"); return; }
        IdentifiantArme arme = arguments[1].equalsIgnoreCase("all") ? null
                : IdentifiantArme.depuisCleTechnique(arguments[1].toLowerCase(Locale.ROOT)).orElse(null);
        if (arme == null && !arguments[1].equalsIgnoreCase("all")) { expediteur.sendMessage("§cArme inconnue."); return; }
        List<IdentifiantArme> armes = arme == null ? List.of(IdentifiantArme.values()) : List.of(arme);
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            for (IdentifiantArme identifiant : armes) distributeur.distribuerForce(identifiant, joueur, expediteur.getName());
        }
        expediteur.sendMessage("§aDistribution terminée.");
    }

    private void gererLePvp(CommandSender expediteur, String[] arguments) {
        if (arguments.length == 2 && arguments[1].equalsIgnoreCase("list")) {
            String liste = pvp.exceptionsPvp().entrySet().stream()
                    .map(entree -> Bukkit.getOfflinePlayer(entree.getKey()).getName() + "=" + (entree.getValue() ? "on" : "off"))
                    .collect(Collectors.joining(", "));
            expediteur.sendMessage("§eExceptions PvP : " + (liste.isBlank() ? "aucune" : liste));
            return;
        }
        if (arguments.length < 3) { expediteur.sendMessage("§c/dtpluginadmin pvp <joueur> <on|off|toggle|default>"); return; }
        Player cible = Bukkit.getPlayerExact(arguments[1]);
        if (cible == null) { expediteur.sendMessage("§cLe joueur doit être connecté."); return; }
        String action = arguments[2].toLowerCase(Locale.ROOT);
        switch (action) {
            case "on" -> pvp.definirLePvp(cible.getUniqueId(), true);
            case "off" -> pvp.definirLePvp(cible.getUniqueId(), false);
            case "toggle" -> pvp.definirLePvp(cible.getUniqueId(), !pvp.pvpEstActifPour(cible.getUniqueId()));
            case "default" -> pvp.retirerLaReglePvp(cible.getUniqueId());
            default -> { expediteur.sendMessage("§cAction inconnue."); return; }
        }
        expediteur.sendMessage("§aPvP de " + cible.getName() + " : "
                + (pvp.pvpEstActifPour(cible.getUniqueId()) ? "activé" : "désactivé"));
    }

    private void gererLesCooldowns(CommandSender expediteur, String[] arguments) {
        if (arguments.length < 2) { expediteur.sendMessage("§c/dtpluginadmin cooldown <reset <joueur>|resetall>"); return; }
        if (arguments[1].equalsIgnoreCase("resetall")) {
            cooldowns.reinitialiserTout();
            expediteur.sendMessage("§aTous les cooldowns ont été réinitialisés.");
        } else if (arguments[1].equalsIgnoreCase("reset") && arguments.length >= 3) {
            Player cible = Bukkit.getPlayerExact(arguments[2]);
            if (cible == null) { expediteur.sendMessage("§cJoueur introuvable."); return; }
            cooldowns.reinitialiser(cible.getUniqueId());
            expediteur.sendMessage("§aCooldowns réinitialisés pour " + cible.getName() + ".");
        }
    }

    private void afficherAide(CommandSender expediteur) {
        expediteur.sendMessage("§6/dtpluginadmin give <arme> [joueur]");
        expediteur.sendMessage("§6/dtpluginadmin giveall <arme|all>");
        expediteur.sendMessage("§6/dtpluginadmin pvp <joueur> <on|off|toggle|default>");
        expediteur.sendMessage("§6/dtpluginadmin pvp list");
        expediteur.sendMessage("§6/dtpluginadmin cooldown <reset <joueur>|resetall>");
        expediteur.sendMessage("§6/dtpluginadmin reload | status");
    }

    private List<String> nomsDesArmes() {
        List<String> noms = new ArrayList<>();
        noms.add("all");
        for (IdentifiantArme arme : IdentifiantArme.values()) noms.add(arme.cleTechnique());
        return noms;
    }

    private List<String> nomsDesJoueurs() { return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(); }

    private List<String> filtrer(List<String> valeurs, String debut) {
        String recherche = debut.toLowerCase(Locale.ROOT);
        return valeurs.stream().filter(valeur -> valeur.toLowerCase(Locale.ROOT).startsWith(recherche)).toList();
    }
}

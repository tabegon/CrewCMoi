package fr.crewcmoi.dtplugin.command;

import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class CommandeTrust implements CommandExecutor, TabCompleter {

    private final GestionnaireDeConfiance confiance;

    public CommandeTrust(GestionnaireDeConfiance confiance) { this.confiance = confiance; }

    @Override
    public boolean onCommand(CommandSender expediteur, Command commande, String alias, String[] arguments) {
        if (!(expediteur instanceof Player joueur)) { expediteur.sendMessage("Commande réservée aux joueurs."); return true; }
        if (arguments.length == 0) { aide(joueur); return true; }
        switch (arguments[0].toLowerCase(Locale.ROOT)) {
            case "list" -> joueur.sendMessage("§eJoueurs de confiance : " + confiance.liste(joueur.getUniqueId()).stream()
                    .map(id -> Bukkit.getOfflinePlayer(id).getName() == null ? id.toString() : Bukkit.getOfflinePlayer(id).getName())
                    .collect(Collectors.joining(", ")));
            case "add", "remove" -> {
                if (arguments.length < 2) { aide(joueur); return true; }
                OfflinePlayer cible = Bukkit.getOfflinePlayer(arguments[1]);
                if (!cible.hasPlayedBefore() && !cible.isOnline()) { joueur.sendMessage("§cJoueur inconnu."); return true; }
                if (cible.getUniqueId().equals(joueur.getUniqueId())) { joueur.sendMessage("§cAction impossible sur vous-même."); return true; }
                boolean resultat = arguments[0].equalsIgnoreCase("add")
                        ? confiance.ajouter(joueur.getUniqueId(), cible.getUniqueId())
                        : confiance.retirer(joueur.getUniqueId(), cible.getUniqueId());
                joueur.sendMessage(resultat ? "§aListe de confiance mise à jour." : "§eAucune modification.");
            }
            default -> aide(joueur);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender expediteur, Command commande, String alias, String[] arguments) {
        if (arguments.length == 1) return filtrer(List.of("add", "remove", "list"), arguments[0]);
        if (arguments.length == 2 && !arguments[0].equalsIgnoreCase("list"))
            return filtrer(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), arguments[1]);
        return List.of();
    }

    private void aide(Player joueur) {
        joueur.sendMessage("§6/trust <add|remove> <joueur>");
        joueur.sendMessage("§6/trust list");
    }

    private List<String> filtrer(List<String> valeurs, String debut) {
        String recherche = debut.toLowerCase(Locale.ROOT);
        return valeurs.stream().filter(valeur -> valeur.toLowerCase(Locale.ROOT).startsWith(recherche)).toList();
    }
}

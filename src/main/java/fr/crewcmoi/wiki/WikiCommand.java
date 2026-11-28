package fr.crewcmoi.wiki;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class WikiCommand implements CommandExecutor {
    private final WikiManager wikiManager;
    public WikiCommand(WikiManager wikiManager) { this.wikiManager = wikiManager; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Cette commande doit être utilisée en jeu.");
            return true;
        }
        wikiManager.open(player);
        return true;
    }
}

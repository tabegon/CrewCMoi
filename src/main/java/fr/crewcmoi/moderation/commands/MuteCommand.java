package fr.crewcmoi.moderation.commands;

import fr.crewcmoi.Main;
import fr.crewcmoi.moderation.managers.MuteManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class MuteCommand implements CommandExecutor, TabCompleter {
    private final Main plugin;
    private final MuteManager muteManager;
    private final boolean mute;

    public MuteCommand(Main plugin, MuteManager muteManager, boolean mute) {
        this.plugin = plugin;
        this.muteManager = muteManager;
        this.mute = mute;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("crew.admin")) {
            sender.sendMessage(ChatColor.RED + "Tu n'as pas la permission d'utiliser cette commande.");
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage : /" + (mute ? "mute" : "unmute") + " <joueur>");
            return true;
        }

        Player online = Bukkit.getPlayerExact(args[0]);
        OfflinePlayer target = online != null ? online : Bukkit.getOfflinePlayer(args[0]);
        if (online == null && !target.hasPlayedBefore()) {
            sender.sendMessage(ChatColor.RED + "Joueur introuvable : " + args[0]);
            return true;
        }

        boolean changed = mute ? muteManager.mute(target.getUniqueId()) : muteManager.unmute(target.getUniqueId());
        if (!changed) {
            sender.sendMessage(ChatColor.YELLOW + target.getName() + (mute ? " est déjà muet." : " n'est pas muet."));
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + target.getName() + (mute ? " ne peut désormais plus parler." : " peut de nouveau parler."));
        if (online != null) {
            online.sendMessage(mute
                    ? ChatColor.RED + "Tu as été réduit au silence par le staff."
                    : ChatColor.GREEN + "Tu peux de nouveau parler dans le chat.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String prefix = args[0].toLowerCase();
        List<String> names = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getName().toLowerCase().startsWith(prefix)) names.add(player.getName());
        }
        return names;
    }
}

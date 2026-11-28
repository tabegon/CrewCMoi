package fr.crewcmoi.moderation.listeners;

import fr.crewcmoi.moderation.managers.MuteManager;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import java.util.Locale;
import java.util.Set;

public final class MuteListener implements Listener {
    private final MuteManager muteManager;

    public MuteListener(MuteManager muteManager) {
        this.muteManager = muteManager;
    }

    private static final Set<String> PRIVATE_MESSAGE_COMMANDS = Set.of(
            "msg", "tell", "w", "whisper", "message", "m", "reply", "r"
    );

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrivateMessageCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        if (message == null || !message.startsWith("/")) return;
        String command = message.substring(1).split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        int namespace = command.indexOf(':');
        if (namespace >= 0) command = command.substring(namespace + 1);
        if (!PRIVATE_MESSAGE_COMMANDS.contains(command)) return;
        if (!muteManager.isMuted(event.getPlayer().getUniqueId())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(ChatColor.RED + "Tu es réduit au silence et ne peux pas envoyer de messages privés.");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!muteManager.isMuted(event.getPlayer().getUniqueId())) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage(ChatColor.RED + "Tu es réduit au silence et ne peux pas parler dans le chat.");
    }
}

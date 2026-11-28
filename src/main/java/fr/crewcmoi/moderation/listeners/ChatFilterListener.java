package fr.crewcmoi.moderation.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Locale;
import java.util.regex.Pattern;

public final class ChatFilterListener implements Listener {
    private static final Pattern BLOCKED_TERMS = Pattern.compile(
            "(?iu)(?<![\\p{L}\\p{N}])(?:ez|tg|ntm|fdp|fils\\s+de\\s+pute|putain|merde|\\bcon(?:ne|nard|nasse)?\\b|connard|connasse|enfoir[eé]|\\bb[aâ]tard\\b|salope|\\bpute\\b|\\bencul[eé]s?\\b|nique|\\bta\\s+gueule\\b|ferme\\s+ta\\s+gueule|fuck(?:er|ing)?|shit|bitch|asshole|dick|motherfucker|retard|abruti|imb[eé]cile|idiot|boloss|bouffon|noob)(?![\\p{L}\\p{N}])"
    );

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String filtered = filter(event.getMessage());
        if (!filtered.equals(event.getMessage())) event.setMessage(filtered);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrivateMessageCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        if (message == null || !message.startsWith("/")) return;
        String[] parts = message.split("\\s+", 2);
        if (parts.length < 2) return;
        String command = parts[0].substring(1).toLowerCase(Locale.ROOT);
        int namespace = command.indexOf(':');
        if (namespace >= 0) command = command.substring(namespace + 1);
        if (!java.util.Set.of("msg", "tell", "w", "whisper", "message", "m", "reply", "r").contains(command)) return;
        String filtered = filter(parts[1]);
        if (!filtered.equals(parts[1])) event.setMessage(parts[0] + " " + filtered);
    }

    private String filter(String message) {
        return BLOCKED_TERMS.matcher(message).replaceAll(match -> "*".repeat(match.group().length()));
    }
}

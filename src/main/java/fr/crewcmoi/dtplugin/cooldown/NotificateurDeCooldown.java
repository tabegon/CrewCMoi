package fr.crewcmoi.dtplugin.cooldown;

import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.FormateurDeDuree;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import java.util.Map;
import org.bukkit.entity.Player;

public final class NotificateurDeCooldown {

    private final GestionnaireDeCooldown cooldowns;
    private final GestionnaireDeMessages messages;

    public NotificateurDeCooldown(GestionnaireDeCooldown cooldowns, GestionnaireDeMessages messages) {
        this.cooldowns = cooldowns;
        this.messages = messages;
    }

    public void notifier(Player joueur, String capacite) {
        long secondes = cooldowns.secondesRestantes(joueur.getUniqueId(), capacite);
        messages.envoyerDansLaBarreDAction(joueur, CleDeMessage.COOLDOWN_ACTIF, Map.of(
                "capacite", messages.nomDeCapacite(capacite),
                "temps", FormateurDeDuree.formater(secondes)));
    }
}

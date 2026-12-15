package fr.crewcmoi.dtplugin.message;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class GestionnaireDeMessages {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final ConfigurationCourante configuration;

    public GestionnaireDeMessages(ConfigurationCourante configuration) {
        this.configuration = configuration;
    }

    public Component composer(CleDeMessage cle, Map<String, String> variables) {
        String texte = configuration.messages().texte(cle);
        for (Map.Entry<String, String> variable : variables.entrySet()) {
            texte = texte.replace("{" + variable.getKey() + "}", variable.getValue());
        }
        return MINI_MESSAGE.deserialize(texte);
    }

    public String composerEnTexte(CleDeMessage cle) {
        return configuration.messages().texte(cle);
    }

    public void envoyer(CommandSender destinataire, CleDeMessage cle, Map<String, String> variables) {
        destinataire.sendMessage(composer(cle, variables));
    }

    public void envoyer(CommandSender destinataire, CleDeMessage cle) {
        envoyer(destinataire, cle, Map.of());
    }

    public void envoyerDansLaBarreDAction(Player joueur, CleDeMessage cle, Map<String, String> variables) {
        joueur.sendActionBar(composer(cle, variables));
    }

    public void diffuser(CleDeMessage cle, Map<String, String> variables) {
        Bukkit.getServer().broadcast(composer(cle, variables));
    }

    public String echapper(String texteBrut) {
        return MINI_MESSAGE.escapeTags(texteBrut);
    }

    public String nomDeCapacite(String identifiant) {
        return configuration.messages().nomDeCapacite(identifiant);
    }
}

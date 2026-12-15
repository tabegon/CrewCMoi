package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import fr.crewcmoi.dtplugin.weapon.ability.ActivateurDeCapacites;
import fr.crewcmoi.dtplugin.weapon.ability.TypeDeDeclencheur;
import java.util.Optional;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class InteractionDesArmesListener implements Listener {

    private final ArmesDuJoueur armesDuJoueur;
    private final GestionnaireArmes armes;
    private final ActivateurDeCapacites activateur;
    private final GestionnaireDeMessages messages;

    public InteractionDesArmesListener(ArmesDuJoueur armesDuJoueur, GestionnaireArmes armes,
                                       ActivateurDeCapacites activateur, GestionnaireDeMessages messages) {
        this.armesDuJoueur = armesDuJoueur;
        this.armes = armes;
        this.activateur = activateur;
        this.messages = messages;
    }

    @EventHandler
    public void quandUnJoueurChangeSesMains(PlayerSwapHandItemsEvent evenement) {
        Player joueur = evenement.getPlayer();
        Optional<ArmePossedee> arme = armesDuJoueur.armeEnMainPrincipale(joueur);
        if (arme.isPresent()) {
            evenement.setCancelled(true);
            activateur.activerLesCapacitesDuClic(joueur, arme.get(), TypeDeDeclencheur.depuis(joueur.isSneaking()));
        } else {
            signalerUneArmeNonReconnue(joueur);
        }
    }

    private void signalerUneArmeNonReconnue(Player joueur) {
        if (armes.estUneArmeNonReconnue(joueur.getInventory().getItemInMainHand())) {
            messages.envoyerDansLaBarreDAction(joueur, CleDeMessage.ARME_INCONNUE, Map.of());
        }
    }
}

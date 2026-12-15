package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import fr.crewcmoi.dtplugin.weapon.ability.ActivateurDeCapacites;
import fr.crewcmoi.dtplugin.weapon.ability.TypeDeDeclencheur;
import java.util.Map;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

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
    public void quandUnJoueurInteragit(PlayerInteractEvent evenement) {
        if (estUnClicDroitAutoriseDeLaMainPrincipale(evenement)) {
            Player joueur = evenement.getPlayer();
            Optional<ArmePossedee> arme = armesDuJoueur.armeEnMainPrincipale(joueur);
            if (arme.isPresent()) {
                activateur.activerLesCapacitesDuClic(joueur, arme.get(), TypeDeDeclencheur.depuis(joueur.isSneaking()));
            } else {
                signalerUneArmeNonReconnue(joueur);
            }
        }
    }

    private boolean estUnClicDroitAutoriseDeLaMainPrincipale(PlayerInteractEvent evenement) {
        Action action = evenement.getAction();
        boolean clicDroit = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
        return evenement.getHand() == EquipmentSlot.HAND && clicDroit && evenement.useItemInHand() != Event.Result.DENY;
    }

    private void signalerUneArmeNonReconnue(Player joueur) {
        if (armes.estUneArmeNonReconnue(joueur.getInventory().getItemInMainHand())) {
            messages.envoyerDansLaBarreDAction(joueur, CleDeMessage.ARME_INCONNUE, Map.of());
        }
    }
}

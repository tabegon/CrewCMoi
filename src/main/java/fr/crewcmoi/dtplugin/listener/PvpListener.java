package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.cooldown.GestionnaireDeCooldown;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.FormateurDeDuree;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.pvp.GestionnairePvp;
import fr.crewcmoi.dtplugin.pvp.GestionnaireDeConfiance;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class PvpListener implements Listener {

    private static final String CAPACITE_DU_MESSAGE = "message_pvp_desactive";
    private static final Duration DELAI_ENTRE_DEUX_MESSAGES = Duration.ofSeconds(3);

    private final GestionnairePvp pvp;
    private final GestionnaireDeMessages messages;
    private final GestionnaireDeCooldown cooldowns;
    private final GestionnaireDeConfiance confiance;

    public PvpListener(GestionnairePvp pvp, GestionnaireDeMessages messages, GestionnaireDeCooldown cooldowns,
                       GestionnaireDeConfiance confiance) {
        this.pvp = pvp;
        this.messages = messages;
        this.cooldowns = cooldowns;
        this.confiance = confiance;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void quandUneEntiteEstBlessee(EntityDamageByEntityEvent evenement) {
        if (evenement.getEntity() instanceof Player victime) {
            Optional<Player> responsable = trouverLeJoueurResponsable(evenement.getDamager());
            if (responsable.isPresent() && !responsable.get().equals(victime)) {
                if (confiance.estTrusted(responsable.get(), victime)) {
                    evenement.setCancelled(true);
                } else if (!pvp.pvpEstActifPour(responsable.get().getUniqueId())
                        || !pvp.pvpEstActifPour(victime.getUniqueId())) {
                    evenement.setCancelled(true);
                    prevenirQueLePvpEstDesactive(responsable.get());
                }
            }
        }
    }

    private Optional<Player> trouverLeJoueurResponsable(Entity source) {
        if (source instanceof Player joueur) {
            return Optional.of(joueur);
        }
        if (source instanceof Projectile projectile && projectile.getShooter() instanceof Player tireur) {
            return Optional.of(tireur);
        }
        if (source instanceof LightningStrike eclair) {
            return Optional.ofNullable(eclair.getCausingPlayer());
        }
        if (source instanceof TNTPrimed dynamite && dynamite.getSource() instanceof Player poseur) {
            return Optional.of(poseur);
        }
        return Optional.empty();
    }

    private void prevenirQueLePvpEstDesactive(Player attaquant) {
        if (cooldowns.estDisponible(attaquant.getUniqueId(), CAPACITE_DU_MESSAGE)) {
            cooldowns.demarrer(attaquant.getUniqueId(), CAPACITE_DU_MESSAGE, DELAI_ENTRE_DEUX_MESSAGES);
            messages.envoyerDansLaBarreDAction(attaquant, CleDeMessage.PVP_DESACTIVE,
                    Map.of("temps", FormateurDeDuree.formater(pvp.secondesAvantLePvp())));
        }
    }
}

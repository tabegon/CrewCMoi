package fr.crewcmoi.economie.listeners;

import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Pont Citizens : redirige les clics sur un PNJ vers ConfiguredEntityInteractionListener.
 * Classe séparée pour que le RTP et les règles fonctionnent aussi sans Citizens.
 */
public final class ConfiguredNpcInteractionListener implements Listener {
    private final ConfiguredEntityInteractionListener delegate;

    public ConfiguredNpcInteractionListener(ConfiguredEntityInteractionListener delegate) {
        this.delegate = delegate;
    }

    @EventHandler(ignoreCancelled = true)
    public void onNpcRightClick(NPCRightClickEvent event) {
        Entity entity = event.getNPC().getEntity();
        if (delegate.handleInteraction(event.getClicker(), event.getNPC().getUniqueId(),
                entity == null ? null : entity.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}

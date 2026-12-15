package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;

public final class ObjetsAuSolListener implements Listener {

    private final GestionnaireArmes armes;

    public ObjetsAuSolListener(GestionnaireArmes armes) {
        this.armes = armes;
    }

    @EventHandler
    public void quandUnObjetApparait(ItemSpawnEvent evenement) {
        Item objet = evenement.getEntity();
        if (armes.identifier(objet.getItemStack()).isPresent()) {
            protegerLObjet(objet);
        }
    }

    private void protegerLObjet(Item objet) {
        objet.setInvulnerable(true);
        objet.setUnlimitedLifetime(true);
        objet.setGlowing(true);
    }
}

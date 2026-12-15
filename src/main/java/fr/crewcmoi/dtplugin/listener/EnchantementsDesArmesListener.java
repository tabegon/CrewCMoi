package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import java.util.List;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class EnchantementsDesArmesListener implements Listener {

    private static final List<Enchantment> INTERDITS = List.of(
            Enchantment.MULTISHOT, Enchantment.FIRE_ASPECT, Enchantment.FLAME);
    private final MarqueurDArme marqueur;

    public EnchantementsDesArmesListener(MarqueurDArme marqueur) { this.marqueur = marqueur; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void quandUnJoueurEnchanteUneArme(EnchantItemEvent evenement) {
        if (!marqueur.possedeUneMarque(evenement.getItem())) return;
        for (Enchantment enchantement : INTERDITS) evenement.getEnchantsToAdd().remove(enchantement);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void quandUneArmeEstPrepareeDansUneEnclume(PrepareAnvilEvent evenement) {
        ItemStack premier = evenement.getInventory().getItem(0);
        ItemStack second = evenement.getInventory().getItem(1);
        if (!marqueur.possedeUneMarque(premier) && !marqueur.possedeUneMarque(second)) return;
        ItemStack resultat = evenement.getResult();
        if (resultat == null || !resultat.hasItemMeta()) return;
        ItemMeta meta = resultat.getItemMeta();
        INTERDITS.forEach(meta::removeEnchant);
        resultat.setItemMeta(meta);
        evenement.setResult(resultat);
    }
}

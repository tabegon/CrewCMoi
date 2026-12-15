package fr.crewcmoi.dtplugin.craft;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class AnalyseurDeTetes {

    private final NamespacedKey cleDeTeteSpeciale;

    public AnalyseurDeTetes(Plugin plugin) {
        this.cleDeTeteSpeciale = new NamespacedKey(plugin, "tete_speciale");
    }

    public boolean estUneTeteDeJoueur(ItemStack item) {
        return item != null && item.getType() == Material.PLAYER_HEAD;
    }

    public boolean estUneTeteDeSquelette(ItemStack item) {
        return item != null && item.getType() == Material.SKELETON_SKULL;
    }

    public CategorieDeTete categorieDe(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.getPersistentDataContainer().has(cleDeTeteSpeciale, PersistentDataType.STRING)) {
            return CategorieDeTete.SPECIALE;
        }
        if (meta instanceof SkullMeta tete && tete.getOwningPlayer() != null) {
            return CategorieDeTete.JOUEUR_PRECIS;
        }
        return CategorieDeTete.GENERIQUE;
    }
}

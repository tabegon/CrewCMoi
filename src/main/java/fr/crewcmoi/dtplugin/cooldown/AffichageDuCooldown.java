package fr.crewcmoi.dtplugin.cooldown;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class AffichageDuCooldown {

    private final Plugin plugin;

    public AffichageDuCooldown(Plugin plugin) {
        this.plugin = plugin;
    }

    public void afficher(Player joueur, ItemStack item, long secondes) {
        if (joueur == null || item == null || item.getType().isAir() || secondes <= 0) {
            return;
        }

        int ticks = (int) ConversionsDeTemps.secondesEnTicks(secondes);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (joueur.isOnline()) {
                // Surcharge compatible avec les versions Bukkit/Paper plus anciennes.
                // Le cooldown est alors partagé par tous les items du même matériau.
                joueur.setCooldown(item.getType(), ticks);
            }
        });
    }
}

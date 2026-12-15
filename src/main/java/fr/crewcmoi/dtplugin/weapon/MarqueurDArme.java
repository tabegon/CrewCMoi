package fr.crewcmoi.dtplugin.weapon;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class MarqueurDArme {

    private final NamespacedKey cleDeLIdentifiant;
    private final NamespacedKey cleDeLInstance;
    private final NamespacedKey cleDuDonAdministrateur;
    private final Plugin plugin;

    public MarqueurDArme(Plugin plugin) {
        this.plugin = plugin;
        this.cleDeLIdentifiant = new NamespacedKey(plugin, "arme_id");
        this.cleDeLInstance = new NamespacedKey(plugin, "arme_instance");
        this.cleDuDonAdministrateur = new NamespacedKey(plugin, "arme_don_administrateur");
    }

    public void marquer(ItemStack item, IdentifiantArme identifiant, UUID instance) {
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer conteneur = meta.getPersistentDataContainer();
        conteneur.set(cleDeLIdentifiant, PersistentDataType.STRING, identifiant.cleTechnique());
        conteneur.set(cleDeLInstance, PersistentDataType.STRING, instance.toString());
        item.setItemMeta(meta);
    }

    public void marquerCommeDonAdministrateur(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(cleDuDonAdministrateur, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
    }

    public boolean estUnDonAdministrateur(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(cleDuDonAdministrateur, PersistentDataType.BYTE);
    }

    public NamespacedKey cleDuGroupeDeCooldown(IdentifiantArme identifiant) {
        return new NamespacedKey(plugin, "cooldown_" + identifiant.cleTechnique());
    }

    public boolean possedeUneMarque(ItemStack item) {
        return lireTexte(item, cleDeLIdentifiant).isPresent();
    }

    public Optional<IdentifiantArme> lireIdentifiant(ItemStack item) {
        return lireTexte(item, cleDeLIdentifiant).flatMap(IdentifiantArme::depuisCleTechnique);
    }

    public Optional<UUID> lireInstance(ItemStack item) {
        return lireTexte(item, cleDeLInstance).flatMap(this::convertirEnIdentifiantUnique);
    }

    private Optional<String> lireTexte(ItemStack item, NamespacedKey cle) {
        if (item != null && item.hasItemMeta()) {
            PersistentDataContainer conteneur = item.getItemMeta().getPersistentDataContainer();
            return Optional.ofNullable(conteneur.get(cle, PersistentDataType.STRING));
        }
        return Optional.empty();
    }

    private Optional<UUID> convertirEnIdentifiantUnique(String texte) {
        try {
            return Optional.of(UUID.fromString(texte));
        } catch (IllegalArgumentException texteInvalide) {
            return Optional.empty();
        }
    }
}

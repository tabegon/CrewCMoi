package fr.crewcmoi.dtplugin.weapon;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class FabriqueDItemsDArmes {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final float DUREE_MINIMALE_DU_COOLDOWN_NATIF = 0.05f;

    private final ConfigurationCourante configuration;
    private final MarqueurDArme marqueur;

    public FabriqueDItemsDArmes(ConfigurationCourante configuration, MarqueurDArme marqueur) {
        this.configuration = configuration;
        this.marqueur = marqueur;
    }

    public ItemStack creerItem(Arme arme, UUID instance) {
        ItemStack item = new ItemStack(arme.materiau());
        ItemMeta meta = item.getItemMeta();

        nommerLItemSiDemande(meta, arme);
        meta.lore(composerLaDescription(arme));
        appliquerLeCustomModelData(meta, arme.identifiant());
        appliquerLesEnchantementsInitiaux(meta, arme.identifiant());
        definirLeGroupeDeCooldown(meta, arme.identifiant());

        item.setItemMeta(meta);
        marqueur.marquer(item, arme.identifiant(), instance);
        return item;
    }

    public ItemStack creerItemAdministrateur(Arme arme, UUID instance) {
        ItemStack item = creerItem(arme, instance);
        marqueur.marquerCommeDonAdministrateur(item);
        return item;
    }

    private void nommerLItemSiDemande(ItemMeta meta, Arme arme) {
        if (arme.nomSurLItem()) {
            meta.displayName(composerLeNom(arme));
        }
    }

    /*
     * L'API du composant UseCooldown a changé selon les versions Paper.
     * La réflexion permet de compiler avec les API où ce composant n'existe
     * pas, tout en l'utilisant automatiquement lorsqu'il est disponible.
     */
    private void definirLeGroupeDeCooldown(ItemMeta meta, IdentifiantArme identifiant) {
        try {
            Method getUseCooldown = meta.getClass().getMethod("getUseCooldown");
            Object cooldown = getUseCooldown.invoke(meta);

            if (cooldown == null) {
                return;
            }

            Method setCooldownGroup = cooldown.getClass().getMethod(
                    "setCooldownGroup", org.bukkit.NamespacedKey.class);
            Method setCooldownSeconds = cooldown.getClass().getMethod(
                    "setCooldownSeconds", float.class);
            Method setUseCooldown = null;
            for (Method method : meta.getClass().getMethods()) {
                if (method.getName().equals("setUseCooldown")
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isAssignableFrom(cooldown.getClass())) {
                    setUseCooldown = method;
                    break;
                }
            }
            if (setUseCooldown == null) {
                return;
            }

            setCooldownGroup.invoke(cooldown, marqueur.cleDuGroupeDeCooldown(identifiant));
            setCooldownSeconds.invoke(cooldown, DUREE_MINIMALE_DU_COOLDOWN_NATIF);
            setUseCooldown.invoke(meta, cooldown);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException
                 | SecurityException exception) {
            // Sur une API plus ancienne, le cooldown natif par groupe n'existe pas.
            // AffichageDuCooldown conserve un cooldown classique par matériau.
        }
    }

    private Component composerLeNom(Arme arme) {
        return MINI_MESSAGE.deserialize(arme.nom()).decoration(TextDecoration.ITALIC, false);
    }

    private List<Component> composerLaDescription(Arme arme) {
        return arme.description().stream()
                .map(ligne -> MINI_MESSAGE.deserialize(ligne).decoration(TextDecoration.ITALIC, false))
                .toList();
    }

    private void appliquerLeCustomModelData(ItemMeta meta, IdentifiantArme identifiant) {
        int valeur = switch (identifiant) {
            case LIFESTEAL_SWORD -> 1;
            case GOD_SWORD -> 2;
            case FIRE_SWORD -> 3;
            case WARDEN_SWORD -> 4;
            case WITHER_SWORD -> 5;
            case ENDERDRAGON_SWORD -> 6;
            case SPEAR, ARC_EXPLOSIF, MACE, LAVA_CROSSBOW, BATTLE_AXE -> 1;
            case TRIDENT_DE_ZEUS -> {
                return;
            }
        };

        try {
            Method getter = meta.getClass().getMethod("getCustomModelDataComponent");
            Object composant = getter.invoke(meta);
            Method setFloats = composant.getClass().getMethod("setFloats", List.class);
            setFloats.invoke(composant, List.of((float) valeur));

            for (Method method : meta.getClass().getMethods()) {
                if (method.getName().equals("setCustomModelDataComponent")
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isAssignableFrom(composant.getClass())) {
                    method.invoke(meta, composant);
                    return;
                }
            }

            meta.setCustomModelData(valeur);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException
                 | SecurityException exception) {
            meta.setCustomModelData(valeur);
        }
    }

    private void appliquerLesEnchantementsInitiaux(ItemMeta meta, IdentifiantArme identifiant) {
        ParametresArmes parametres = configuration.parametresDesArmes();
        switch (identifiant) {
            case TRIDENT_DE_ZEUS -> meta.addEnchant(Enchantment.RIPTIDE, parametres.tridentDeZeus().niveauDeRiptide(), true);
            default -> {
            }
        }
    }
}

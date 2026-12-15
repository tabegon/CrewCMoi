package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.weapon.Arme;
import fr.crewcmoi.dtplugin.weapon.FabriqueDItemsDArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;

public final class GestionnaireDeCrafts {

    private static final String PREFIXE_DE_LA_CLE = "arme_";

    private final Plugin plugin;
    private final ConfigurationCourante configuration;
    private final FabriqueDItemsDArmes fabrique;
    private final List<NamespacedKey> clesEnregistrees = new ArrayList<>();

    public GestionnaireDeCrafts(Plugin plugin, ConfigurationCourante configuration, FabriqueDItemsDArmes fabrique) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.fabrique = fabrique;
    }

    public void enregistrerLesRecettes() {
        retirerLesRecettes();
        for (RecetteDArme recette : configuration.recettes().values()) {
            enregistrerUneRecette(recette);
        }
    }

    public void retirerLesRecettes() {
        for (NamespacedKey cle : clesEnregistrees) {
            Bukkit.removeRecipe(cle);
        }
        clesEnregistrees.clear();
    }

    public Optional<IdentifiantArme> identifierLArmeDeLaRecette(Recipe recette) {
        if (recette instanceof ShapedRecipe avecForme && recetteAppartientAuPlugin(avecForme.getKey())) {
            String cle = avecForme.getKey().getKey();
            return IdentifiantArme.depuisCleTechnique(cle.substring(PREFIXE_DE_LA_CLE.length()));
        }
        return Optional.empty();
    }

    private boolean recetteAppartientAuPlugin(NamespacedKey cle) {
        String espaceDeNoms = creerLaCle(PREFIXE_DE_LA_CLE).getNamespace();
        return cle.getNamespace().equals(espaceDeNoms) && cle.getKey().startsWith(PREFIXE_DE_LA_CLE);
    }

    private NamespacedKey creerLaCle(String suffixe) {
        return new NamespacedKey(plugin, suffixe);
    }

    private void enregistrerUneRecette(RecetteDArme recette) {
        Arme arme = configuration.arme(recette.arme());
        NamespacedKey cle = creerLaCle(PREFIXE_DE_LA_CLE + recette.arme().cleTechnique());
        ItemStack modele = fabrique.creerItem(arme, UUID.randomUUID());
        ShapedRecipe recetteBukkit = new ShapedRecipe(cle, modele);
        recetteBukkit.shape(recette.forme().toArray(new String[0]));
        for (Map.Entry<Character, Material> ingredient : recette.legende().entrySet()) {
            recetteBukkit.setIngredient(ingredient.getKey(), ingredient.getValue());
        }
        Bukkit.addRecipe(recetteBukkit);
        clesEnregistrees.add(cle);
    }
}

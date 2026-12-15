package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ValidateurDeCraft {

    private final ConfigurationCourante configuration;
    private final RegistreDesCrafts registre;
    private final MarqueurDArme marqueur;

    public ValidateurDeCraft(ConfigurationCourante configuration, RegistreDesCrafts registre, MarqueurDArme marqueur) {
        this.configuration = configuration;
        this.registre = registre;
        this.marqueur = marqueur;
    }

    public VerdictDeCraft valider(Player joueur, IdentifiantArme arme, ItemStack[] grille) {
        RecetteDArme recette = configuration.recettes().get(arme);
        if (registre.armeDejaFabriquee(arme)) {
            return VerdictDeCraft.DEJA_FABRIQUEE;
        }
        if (!recette.autoriseDansLEnvironnement(joueur.getWorld().getEnvironment().name())) {
            return VerdictDeCraft.ENVIRONNEMENT_INTERDIT;
        }
        if (grilleContientUneArmeLegendaire(grille)) {
            return VerdictDeCraft.INGREDIENT_LEGENDAIRE;
        }
        if (compterLesEmplacements(grille).equals(recette.quantites())) {
            return VerdictDeCraft.AUTORISE;
        }
        return VerdictDeCraft.INGREDIENTS_INCORRECTS;
    }

    private boolean grilleContientUneArmeLegendaire(ItemStack[] grille) {
        for (ItemStack item : grille) {
            if (marqueur.possedeUneMarque(item)) {
                return true;
            }
        }
        return false;
    }

    private Map<Material, Integer> compterLesEmplacements(ItemStack[] grille) {
        Map<Material, Integer> comptes = new EnumMap<>(Material.class);
        for (ItemStack item : grille) {
            if (item != null && !item.getType().isAir()) {
                comptes.merge(item.getType(), 1, Integer::sum);
            }
        }
        return comptes;
    }
}

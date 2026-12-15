package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.DonneesDesArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.List;
import java.util.Optional;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class CapaciteSharpnessEvolutive
        implements CapaciteSurElimination, CapaciteSurMortDuDetenteur, CapaciteSynchronisee {

    private static final String CLE_DE_LA_SHARPNESS = "sharpness";

    private final ConfigurationCourante configuration;
    private final DonneesDesArmes donnees;

    public CapaciteSharpnessEvolutive(ConfigurationCourante configuration, DonneesDesArmes donnees) {
        this.configuration = configuration;
        this.donnees = donnees;
    }

    @Override
    public String identifiant() {
        return "sharpness_evolutive";
    }

    @Override
    public void apresUneElimination(Player tueur, Player victime) {
        ParametresArmes.GodSword parametres = parametres();
        int nouvelleSharpness = CalculsDeProgression.sharpnessApresUneElimination(
                lireLaSharpness(), parametres.gainParElimination(), parametres.sharpnessMaximale());
        donnees.ecrireEntier(IdentifiantArme.GOD_SWORD, CLE_DE_LA_SHARPNESS, nouvelleSharpness);
        appliquerSurLArmeEnMain(tueur, nouvelleSharpness);
    }

    @Override
    public void quandLeDetenteurMeurt(Player detenteur, List<ItemStack> objetsLaches, ArmePossedee arme) {
        ParametresArmes.GodSword parametres = parametres();
        int nouvelleSharpness = CalculsDeProgression.sharpnessApresLaMort(
                lireLaSharpness(), parametres.perteALaMort(), parametres.sharpnessInitiale());
        donnees.ecrireEntier(IdentifiantArme.GOD_SWORD, CLE_DE_LA_SHARPNESS, nouvelleSharpness);
        ItemStack copie = arme.item().clone();
        definirLaSharpness(copie, nouvelleSharpness);
        objetsLaches.set(arme.emplacement(), copie);
    }

    @Override
    public void synchroniser(Player joueur, Optional<ArmePossedee> arme) {
        if (arme.isPresent()) {
            ItemStack item = arme.get().item();
            if (item.getEnchantmentLevel(Enchantment.SHARPNESS) != lireLaSharpness()) {
                definirLaSharpness(item, lireLaSharpness());
                joueur.getInventory().setItem(arme.get().emplacement(), item);
            }
        }
    }

    private ParametresArmes.GodSword parametres() {
        return configuration.parametresDesArmes().godSword();
    }

    private int lireLaSharpness() {
        return donnees.lireEntier(IdentifiantArme.GOD_SWORD, CLE_DE_LA_SHARPNESS, parametres().sharpnessInitiale());
    }

    private void appliquerSurLArmeEnMain(Player joueur, int niveau) {
        ItemStack item = joueur.getInventory().getItemInMainHand();
        definirLaSharpness(item, niveau);
        joueur.getInventory().setItemInMainHand(item);
    }

    private void definirLaSharpness(ItemStack item, int niveau) {
        ItemMeta meta = item.getItemMeta();
        if (niveau <= 0) {
            meta.removeEnchant(Enchantment.SHARPNESS);
        } else {
            meta.addEnchant(Enchantment.SHARPNESS, niveau, true);
        }
        item.setItemMeta(meta);
    }
}

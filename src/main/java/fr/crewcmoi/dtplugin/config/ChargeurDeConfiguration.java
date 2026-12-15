package fr.crewcmoi.dtplugin.config;

import fr.crewcmoi.dtplugin.message.CatalogueDeMessages;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public final class ChargeurDeConfiguration {

    private static final List<String> FICHIERS_DE_CONFIGURATION = List.of("config.yml", "weapons.yml", "messages.yml");

    private final Plugin plugin;
    private final LecteurDeParametresArmes lecteurDeParametresArmes = new LecteurDeParametresArmes();
    private final ConstructeurDArmes constructeurDArmes = new ConstructeurDArmes();

    public ChargeurDeConfiguration(Plugin plugin) {
        this.plugin = plugin;
    }

    public void copierLesFichiersParDefautSiAbsents() {
        for (String nomDuFichier : FICHIERS_DE_CONFIGURATION) {
            if (!new File(plugin.getDataFolder(), nomDuFichier).exists()) {
                plugin.saveResource(nomDuFichier, false);
            }
        }
    }

    public ConfigurationChargee charger() {
        LectureDeSection config = lireLeFichier("config.yml");
        LectureDeSection armes = lireLeFichier("weapons.yml").sousSection("weapons");
        LectureDeSection messages = lireLeFichier("messages.yml");
        ParametresPlugin parametres = new ParametresPlugin(
                lireLEvenement(config.sousSection("event")),
                lireLePvp(config.sousSection("pvp")),
                lireLeSuivi(config.sousSection("tracking")),
                lireLaPersistance(config.sousSection("persistence")),
                lecteurDeParametresArmes.lire(armes));
        return new ConfigurationChargee(
                parametres,
                constructeurDArmes.construireLesArmes(armes),
                constructeurDArmes.construireLesRecettes(armes),
                CatalogueDeMessages.lire(messages));
    }

    private LectureDeSection lireLeFichier(String nomDuFichier) {
        File fichier = new File(plugin.getDataFolder(), nomDuFichier);
        YamlConfiguration contenu = new YamlConfiguration();
        try {
            contenu.load(fichier);
        } catch (IOException | InvalidConfigurationException erreur) {
            throw new ErreurDeConfiguration("Lecture impossible de " + nomDuFichier + " : " + erreur.getMessage(), erreur);
        }
        return new LectureDeSection(contenu, nomDuFichier);
    }

    private ParametresPlugin.Evenement lireLEvenement(LectureDeSection section) {
        return new ParametresPlugin.Evenement(section.entier("duration-hours"));
    }

    private ParametresPlugin.Pvp lireLePvp(LectureDeSection section) {
        return new ParametresPlugin.Pvp(section.entier("delay-seconds"));
    }

    private ParametresPlugin.Suivi lireLeSuivi(LectureDeSection section) {
        return new ParametresPlugin.Suivi(section.entier("refresh-interval-ticks"));
    }

    private ParametresPlugin.Persistance lireLaPersistance(LectureDeSection section) {
        return new ParametresPlugin.Persistance(section.texte("database-file"));
    }
}

package fr.crewcmoi.dtplugin.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;

public final class LectureDeSection {

    private final ConfigurationSection section;
    private final String cheminDeLaSection;

    public LectureDeSection(ConfigurationSection section, String cheminDeLaSection) {
        this.section = section;
        this.cheminDeLaSection = cheminDeLaSection;
    }

    public String chemin(String cle) {
        return cheminDeLaSection + "." + cle;
    }

    public LectureDeSection sousSection(String cle) {
        ConfigurationSection sousSection = section.getConfigurationSection(cle);
        if (sousSection != null) {
            return new LectureDeSection(sousSection, chemin(cle));
        }
        throw new ErreurDeConfiguration("Section manquante : " + chemin(cle));
    }

    public Set<String> cles() {
        return section.getKeys(false);
    }

    public int entier(String cle) {
        Object valeur = section.get(cle);
        if (valeur instanceof Integer entier) {
            return entier;
        }
        throw new ErreurDeConfiguration("Nombre entier attendu pour " + chemin(cle) + " (valeur lue : " + valeur + ")");
    }

    public double decimal(String cle) {
        Object valeur = section.get(cle);
        if (valeur instanceof Number nombre) {
            return nombre.doubleValue();
        }
        throw new ErreurDeConfiguration("Nombre attendu pour " + chemin(cle) + " (valeur lue : " + valeur + ")");
    }

    public boolean booleen(String cle) {
        Object valeur = section.get(cle);
        if (valeur instanceof Boolean booleen) {
            return booleen;
        }
        throw new ErreurDeConfiguration("Booléen (true ou false) attendu pour " + chemin(cle) + " (valeur lue : " + valeur + ")");
    }

    public String texte(String cle) {
        Object valeur = section.get(cle);
        if (valeur instanceof String texte) {
            return texte;
        }
        throw new ErreurDeConfiguration("Texte attendu pour " + chemin(cle) + " (valeur lue : " + valeur + ")");
    }

    public String texteOuValeurParDefaut(String cle, String valeurParDefaut) {
        if (section.contains(cle)) {
            return texte(cle);
        }
        return valeurParDefaut;
    }

    public List<String> listeDeTextes(String cle) {
        List<?> valeurs = section.getList(cle);
        if (valeurs != null) {
            return convertirEnTextes(cle, valeurs);
        }
        throw new ErreurDeConfiguration("Liste attendue pour " + chemin(cle));
    }

    private List<String> convertirEnTextes(String cle, List<?> valeurs) {
        List<String> textes = new ArrayList<>();
        for (Object valeur : valeurs) {
            if (valeur instanceof String texte) {
                textes.add(texte);
            } else {
                throw new ErreurDeConfiguration("Chaque élément de " + chemin(cle) + " doit être un texte");
            }
        }
        return textes;
    }
}

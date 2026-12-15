package fr.crewcmoi.dtplugin.config;

import fr.crewcmoi.dtplugin.craft.RecetteDArme;
import fr.crewcmoi.dtplugin.weapon.Arme;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;

public final class ConstructeurDArmes {

    private static final String TOUS_LES_ENVIRONNEMENTS = "ANY";

    public Map<IdentifiantArme, Arme> construireLesArmes(LectureDeSection armes) {
        Map<IdentifiantArme, Arme> definitions = new EnumMap<>(IdentifiantArme.class);
        for (IdentifiantArme identifiant : IdentifiantArme.values()) {
            LectureDeSection section = armes.sousSection(identifiant.cleTechnique());
            definitions.put(identifiant, construireUneArme(identifiant, section));
        }
        return definitions;
    }

    public Map<IdentifiantArme, RecetteDArme> construireLesRecettes(LectureDeSection armes) {
        Map<IdentifiantArme, RecetteDArme> recettes = new EnumMap<>(IdentifiantArme.class);
        for (IdentifiantArme identifiant : IdentifiantArme.values()) {
            LectureDeSection section = armes.sousSection(identifiant.cleTechnique());
            recettes.put(identifiant, construireUneRecette(identifiant, section));
        }
        return recettes;
    }

    private Arme construireUneArme(IdentifiantArme identifiant, LectureDeSection section) {
        String nom = Verifications.exigerTexteNonVide(section.chemin("name"), section.texte("name"));
        return new Arme(identifiant, nom, section.booleen("rename-item"), lireLeMateriau(section, "material"),
                section.listeDeTextes("description"));
    }

    private RecetteDArme construireUneRecette(IdentifiantArme identifiant, LectureDeSection section) {
        LectureDeSection craft = section.sousSection("craft");
        LectureDeSection ingredients = craft.sousSection("ingredients");
        List<String> forme = craft.listeDeTextes("shape");
        Map<String, String> nomsParSymbole = lireLesNomsParSymbole(ingredients);
        Verifications.exigerFormeValide(craft.chemin("shape"), forme, nomsParSymbole);
        String environnement = Verifications.exigerEnvironnementValide(craft.chemin("environment"),
                craft.texteOuValeurParDefaut("environment", TOUS_LES_ENVIRONNEMENTS));
        return new RecetteDArme(identifiant, forme, convertirEnMateriaux(ingredients, nomsParSymbole), environnement);
    }

    private Map<String, String> lireLesNomsParSymbole(LectureDeSection ingredients) {
        Map<String, String> noms = new LinkedHashMap<>();
        for (String symbole : ingredients.cles()) {
            noms.put(symbole, ingredients.texte(symbole));
        }
        return noms;
    }

    private Map<Character, Material> convertirEnMateriaux(LectureDeSection ingredients, Map<String, String> nomsParSymbole) {
        Map<Character, Material> materiaux = new LinkedHashMap<>();
        for (Map.Entry<String, String> ingredient : nomsParSymbole.entrySet()) {
            Material materiau = trouverLeMateriau(ingredients.chemin(ingredient.getKey()), ingredient.getValue());
            materiaux.put(ingredient.getKey().charAt(0), materiau);
        }
        return materiaux;
    }

    private Material lireLeMateriau(LectureDeSection section, String cle) {
        return trouverLeMateriau(section.chemin(cle), section.texte(cle));
    }

    private Material trouverLeMateriau(String chemin, String nom) {
        Material materiau = Material.matchMaterial(nom);
        if (materiau != null && materiau.isItem()) {
            return materiau;
        }
        throw new ErreurDeConfiguration(chemin + " : objet Minecraft inconnu sur ce serveur « " + nom + " »");
    }
}

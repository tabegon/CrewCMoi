package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;

public record RecetteDArme(IdentifiantArme arme, List<String> forme, Map<Character, Material> legende,
                           String environnementRequis) {

    private static final String TOUS_LES_ENVIRONNEMENTS = "ANY";
    private static final char CASE_VIDE = ' ';

    public Map<Material, Integer> quantites() {
        Map<Material, Integer> quantites = new EnumMap<>(Material.class);
        for (String ligne : forme) {
            for (char symbole : ligne.toCharArray()) {
                if (symbole != CASE_VIDE) {
                    quantites.merge(legende.get(symbole), 1, Integer::sum);
                }
            }
        }
        return quantites;
    }

    public boolean estLimiteeAUnEnvironnement() {
        return !TOUS_LES_ENVIRONNEMENTS.equals(environnementRequis);
    }

    public boolean autoriseDansLEnvironnement(String nomDeLEnvironnement) {
        return !estLimiteeAUnEnvironnement() || environnementRequis.equals(nomDeLEnvironnement);
    }
}

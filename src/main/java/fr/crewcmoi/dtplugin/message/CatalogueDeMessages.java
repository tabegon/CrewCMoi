package fr.crewcmoi.dtplugin.message;

import fr.crewcmoi.dtplugin.config.LectureDeSection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public record CatalogueDeMessages(Map<CleDeMessage, String> textes, Map<String, String> nomsDeCapacites) {

    public static CatalogueDeMessages lire(LectureDeSection racine) {
        Map<CleDeMessage, String> textes = new EnumMap<>(CleDeMessage.class);
        for (CleDeMessage cle : CleDeMessage.values()) {
            textes.put(cle, racine.texte(cle.cheminDansLeFichier()));
        }
        return new CatalogueDeMessages(textes, lireLesNomsDeCapacites(racine.sousSection("capacites")));
    }

    public String texte(CleDeMessage cle) {
        return textes.get(cle);
    }

    public String nomDeCapacite(String identifiant) {
        return nomsDeCapacites.getOrDefault(identifiant, identifiant);
    }

    private static Map<String, String> lireLesNomsDeCapacites(LectureDeSection section) {
        Map<String, String> noms = new HashMap<>();
        for (String identifiant : section.cles()) {
            noms.put(identifiant, section.texte(identifiant));
        }
        return noms;
    }
}

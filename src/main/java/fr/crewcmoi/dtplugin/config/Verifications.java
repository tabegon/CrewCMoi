package fr.crewcmoi.dtplugin.config;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Verifications {

    private static final int TAILLE_MAXIMALE_DE_LA_FORME = 3;
    private static final char CASE_VIDE = ' ';
    private static final Set<String> ENVIRONNEMENTS_AUTORISES = Set.of("ANY", "NORMAL", "NETHER", "THE_END");

    private Verifications() {
    }

    public static int exigerEntierPositif(String cle, int valeur) {
        if (valeur > 0) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " doit être supérieur à 0 (valeur reçue : " + valeur + ")");
    }

    public static int exigerEntierPositifOuNul(String cle, int valeur) {
        if (valeur >= 0) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " ne peut pas être négatif (valeur reçue : " + valeur + ")");
    }

    public static int exigerEntierEntre(String cle, int valeur, int minimum, int maximum) {
        if (valeur >= minimum && valeur <= maximum) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " doit être compris entre " + minimum + " et " + maximum
                + " (valeur reçue : " + valeur + ")");
    }

    public static double exigerDecimalPositif(String cle, double valeur) {
        if (valeur > 0) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " doit être supérieur à 0 (valeur reçue : " + valeur + ")");
    }

    public static double exigerDecimalSuperieurOuEgal(String cle, double valeur, double minimum) {
        if (valeur >= minimum) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " doit être supérieur ou égal à " + minimum
                + " (valeur reçue : " + valeur + ")");
    }

    public static String exigerTexteNonVide(String cle, String valeur) {
        if (valeur != null && !valeur.isBlank()) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " ne peut pas être vide");
    }

    public static String exigerNomDeFichierSimple(String cle, String valeur) {
        String nom = exigerTexteNonVide(cle, valeur);
        if (nom.indexOf('/') < 0 && nom.indexOf('\\') < 0 && !nom.contains("..")) {
            return nom;
        }
        throw new ErreurDeConfiguration(cle + " doit être un nom de fichier simple (valeur reçue : " + nom + ")");
    }

    public static String exigerEnvironnementValide(String cle, String valeur) {
        if (ENVIRONNEMENTS_AUTORISES.contains(valeur)) {
            return valeur;
        }
        throw new ErreurDeConfiguration(cle + " doit valoir l'une de ces valeurs : " + ENVIRONNEMENTS_AUTORISES
                + " (valeur reçue : " + valeur + ")");
    }

    public static List<String> exigerFormeValide(String cle, List<String> forme, Map<String, String> legende) {
        exigerFormeRectangulaire(cle, forme);
        Set<Character> symbolesUtilises = new HashSet<>();
        for (String ligne : forme) {
            for (char symbole : ligne.toCharArray()) {
                if (symbole != CASE_VIDE) {
                    exigerSymboleDefini(cle, symbole, legende);
                    symbolesUtilises.add(symbole);
                }
            }
        }
        exigerLegendeUtilisee(cle, legende, symbolesUtilises);
        return forme;
    }

    private static void exigerFormeRectangulaire(String cle, List<String> forme) {
        boolean nombreDeLignesValide = !forme.isEmpty() && forme.size() <= TAILLE_MAXIMALE_DE_LA_FORME;
        if (nombreDeLignesValide && toutesLesLignesOntLaMemeLargeurValide(forme)) {
            return;
        }
        throw new ErreurDeConfiguration(cle + " doit contenir de 1 à " + TAILLE_MAXIMALE_DE_LA_FORME
                + " lignes de même largeur (1 à " + TAILLE_MAXIMALE_DE_LA_FORME + " caractères)");
    }

    private static boolean toutesLesLignesOntLaMemeLargeurValide(List<String> forme) {
        int largeur = forme.get(0).length();
        boolean largeurAutorisee = largeur >= 1 && largeur <= TAILLE_MAXIMALE_DE_LA_FORME;
        return largeurAutorisee && forme.stream().allMatch(ligne -> ligne.length() == largeur);
    }

    private static void exigerSymboleDefini(String cle, char symbole, Map<String, String> legende) {
        if (!legende.containsKey(String.valueOf(symbole))) {
            throw new ErreurDeConfiguration(cle + " utilise le symbole « " + symbole + " » absent de la liste des ingrédients");
        }
    }

    private static void exigerLegendeUtilisee(String cle, Map<String, String> legende, Set<Character> symbolesUtilises) {
        for (String symbole : legende.keySet()) {
            boolean symboleValide = symbole.length() == 1 && symbole.charAt(0) != CASE_VIDE
                    && symbolesUtilises.contains(symbole.charAt(0));
            if (!symboleValide) {
                throw new ErreurDeConfiguration(cle + " : l'ingrédient « " + symbole
                        + " » n'est pas un symbole unique utilisé dans la forme");
            }
        }
    }
}

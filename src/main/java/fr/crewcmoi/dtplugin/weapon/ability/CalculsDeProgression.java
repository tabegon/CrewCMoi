package fr.crewcmoi.dtplugin.weapon.ability;

public final class CalculsDeProgression {

    private CalculsDeProgression() {
    }

    public static int coeursApresUneElimination(int coeursActuels, int coeursMaximum) {
        return Math.min(coeursMaximum, Math.max(0, coeursActuels) + 1);
    }

    public static int sharpnessApresUneElimination(int sharpnessActuelle, int gain, int sharpnessMaximale) {
        return Math.min(sharpnessMaximale, sharpnessActuelle + gain);
    }

    public static int sharpnessApresLaMort(int sharpnessActuelle, int perte, int sharpnessMinimale) {
        return Math.max(sharpnessMinimale, sharpnessActuelle - perte);
    }
}

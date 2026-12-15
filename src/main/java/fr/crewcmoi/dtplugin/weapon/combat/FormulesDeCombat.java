package fr.crewcmoi.dtplugin.weapon.combat;

public final class FormulesDeCombat {

    private FormulesDeCombat() {
    }

    public static double degatsSelonLaDistance(double distance, double degatsDeBase, double degatsParBloc,
                                               double degatsMaximum) {
        double degats = degatsDeBase + Math.max(0.0, distance) * degatsParBloc;
        return Math.min(degats, degatsMaximum);
    }

    public static boolean distanceDepasseLaPortee(double distance, double portee) {
        return distance > portee;
    }
}

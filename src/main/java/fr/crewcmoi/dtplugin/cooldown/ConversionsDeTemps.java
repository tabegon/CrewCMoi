package fr.crewcmoi.dtplugin.cooldown;

public final class ConversionsDeTemps {

    private static final long TICKS_PAR_SECONDE = 20L;

    private ConversionsDeTemps() {
    }

    public static long secondesEnTicks(double secondes) {
        return Math.round(secondes * TICKS_PAR_SECONDE);
    }
}

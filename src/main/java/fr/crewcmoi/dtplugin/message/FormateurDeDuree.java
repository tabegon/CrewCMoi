package fr.crewcmoi.dtplugin.message;

import java.util.Locale;

public final class FormateurDeDuree {

    private static final long SECONDES_PAR_HEURE = 3600L;
    private static final long SECONDES_PAR_MINUTE = 60L;

    private FormateurDeDuree() {
    }

    public static String formater(long secondesTotales) {
        long secondesPositives = Math.max(0L, secondesTotales);
        long heures = secondesPositives / SECONDES_PAR_HEURE;
        long minutes = (secondesPositives % SECONDES_PAR_HEURE) / SECONDES_PAR_MINUTE;
        long secondes = secondesPositives % SECONDES_PAR_MINUTE;
        if (heures > 0) {
            return String.format(Locale.ROOT, "%dh %02dmin %02ds", heures, minutes, secondes);
        }
        if (minutes > 0) {
            return String.format(Locale.ROOT, "%dmin %02ds", minutes, secondes);
        }
        return secondes + "s";
    }
}

package fr.crewcmoi.dtplugin.cooldown;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class GestionnaireDeCooldown {

    private static final long MILLISECONDES_PAR_SECONDE = 1000L;

    private final LongSupplier horlogeEnMillis;
    private final Map<CleDeCooldown, Long> finsDeCooldown = new ConcurrentHashMap<>();

    public GestionnaireDeCooldown(LongSupplier horlogeEnMillis) {
        this.horlogeEnMillis = horlogeEnMillis;
    }

    public void demarrer(UUID joueur, String capacite, Duration duree) {
        long fin = horlogeEnMillis.getAsLong() + duree.toMillis();
        finsDeCooldown.put(new CleDeCooldown(joueur, capacite), fin);
    }

    public boolean estDisponible(UUID joueur, String capacite) {
        return millisecondesRestantes(joueur, capacite) == 0L;
    }

    public long secondesRestantes(UUID joueur, String capacite) {
        long millisecondes = millisecondesRestantes(joueur, capacite);
        return (millisecondes + MILLISECONDES_PAR_SECONDE - 1L) / MILLISECONDES_PAR_SECONDE;
    }

    public void reinitialiser(UUID joueur) {
        finsDeCooldown.keySet().removeIf(cle -> cle.joueur().equals(joueur));
    }

    public void reinitialiserTout() {
        finsDeCooldown.clear();
    }

    public void purgerLesCooldownsTermines() {
        long maintenant = horlogeEnMillis.getAsLong();
        finsDeCooldown.values().removeIf(fin -> fin <= maintenant);
    }

    private long millisecondesRestantes(UUID joueur, String capacite) {
        Long fin = finsDeCooldown.get(new CleDeCooldown(joueur, capacite));
        if (fin != null) {
            return Math.max(0L, fin - horlogeEnMillis.getAsLong());
        }
        return 0L;
    }
}

package fr.crewcmoi.dtplugin.weapon.combat;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Warden;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class SuiviDesWardens {

    private final Plugin plugin;
    private final Map<UUID, InvocationDeWarden> invocations = new ConcurrentHashMap<>();

    public SuiviDesWardens(Plugin plugin) {
        this.plugin = plugin;
    }

    public void enregistrer(Warden warden, UUID proprietaire, long dureeEnTicks) {
        UUID identifiant = warden.getUniqueId();
        BukkitTask expiration = Bukkit.getScheduler().runTaskLater(plugin, () -> congedier(identifiant), dureeEnTicks);
        invocations.put(identifiant, new InvocationDeWarden(proprietaire, expiration));
    }

    public boolean estUneInvocation(Entity entite) {
        return invocations.containsKey(entite.getUniqueId());
    }

    public Optional<UUID> proprietaireDe(Entity entite) {
        InvocationDeWarden invocation = invocations.get(entite.getUniqueId());
        if (invocation != null) {
            return Optional.of(invocation.proprietaire());
        }
        return Optional.empty();
    }

    public void oublier(UUID identifiant) {
        InvocationDeWarden invocation = invocations.remove(identifiant);
        if (invocation != null) {
            invocation.expiration().cancel();
        }
    }

    public void congedier(UUID identifiant) {
        oublier(identifiant);
        Entity warden = Bukkit.getEntity(identifiant);
        if (warden != null) {
            warden.remove();
        }
    }

    public void congedierTout() {
        for (UUID identifiant : new ArrayList<>(invocations.keySet())) {
            congedier(identifiant);
        }
    }

    private record InvocationDeWarden(UUID proprietaire, BukkitTask expiration) {
    }
}

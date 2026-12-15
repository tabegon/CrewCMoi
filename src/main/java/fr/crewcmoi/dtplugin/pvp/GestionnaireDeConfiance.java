package fr.crewcmoi.dtplugin.pvp;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class GestionnaireDeConfiance {

    private final File fichier;
    private final Map<UUID, Set<UUID>> relations = new HashMap<>();

    public GestionnaireDeConfiance(Plugin plugin) {
        fichier = new File(plugin.getDataFolder(), "trust.yml");
        charger();
    }

    public boolean ajouter(UUID proprietaire, UUID joueur) {
        boolean ajoute = relations.computeIfAbsent(proprietaire, cle -> new HashSet<>()).add(joueur);
        if (ajoute) sauvegarder();
        return ajoute;
    }

    public boolean retirer(UUID proprietaire, UUID joueur) {
        Set<UUID> joueurs = relations.get(proprietaire);
        if (joueurs == null || !joueurs.remove(joueur)) return false;
        if (joueurs.isEmpty()) relations.remove(proprietaire);
        sauvegarder();
        return true;
    }

    public Set<UUID> liste(UUID proprietaire) {
        return Set.copyOf(relations.getOrDefault(proprietaire, Set.of()));
    }

    public boolean estTrusted(Player source, Player cible) {
        return source.getUniqueId().equals(cible.getUniqueId())
                || relations.getOrDefault(source.getUniqueId(), Set.of()).contains(cible.getUniqueId())
                || relations.getOrDefault(cible.getUniqueId(), Set.of()).contains(source.getUniqueId());
    }

    private void charger() {
        if (!fichier.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(fichier);
        for (String cle : config.getKeys(false)) {
            try {
                UUID proprietaire = UUID.fromString(cle);
                Set<UUID> joueurs = new HashSet<>();
                for (String valeur : config.getStringList(cle)) {
                    try { joueurs.add(UUID.fromString(valeur)); }
                    catch (IllegalArgumentException ignore) { }
                }
                relations.put(proprietaire, joueurs);
            } catch (IllegalArgumentException ignore) { }
        }
    }

    private void sauvegarder() {
        YamlConfiguration config = new YamlConfiguration();
        relations.forEach((proprietaire, joueurs) ->
                config.set(proprietaire.toString(), joueurs.stream().map(UUID::toString).toList()));
        try { config.save(fichier); }
        catch (IOException exception) { throw new IllegalStateException("Sauvegarde trust impossible", exception); }
    }
}

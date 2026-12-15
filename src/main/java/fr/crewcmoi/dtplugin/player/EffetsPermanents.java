package fr.crewcmoi.dtplugin.player;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.EffetDemande;
import fr.crewcmoi.dtplugin.config.TypeDEffet;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class EffetsPermanents {

    private static final int DUREE_DES_EFFETS_EN_TICKS = 100;

    private final ConfigurationCourante configuration;
    private final Map<UUID, Set<PotionEffectType>> effetsAccordes = new ConcurrentHashMap<>();

    public EffetsPermanents(ConfigurationCourante configuration) {
        this.configuration = configuration;
    }

    public void appliquer(Player joueur, Set<IdentifiantArme> armesPossedees) {
        Map<PotionEffectType, Integer> effetsVoulus = calculerLesEffetsVoulus(armesPossedees);
        retirerLesEffetsDevenusInutiles(joueur, effetsVoulus.keySet());
        accorderLesEffets(joueur, effetsVoulus);
        memoriserLesEffetsAccordes(joueur.getUniqueId(), effetsVoulus.keySet());
    }

    public void oublier(UUID joueur) {
        effetsAccordes.remove(joueur);
    }

    private Map<PotionEffectType, Integer> calculerLesEffetsVoulus(Set<IdentifiantArme> armesPossedees) {
        Map<PotionEffectType, Integer> amplificateurs = new HashMap<>();
        for (IdentifiantArme arme : armesPossedees) {
            for (EffetDemande effet : configuration.parametresDesArmes().effetsPermanentsDe(arme)) {
                amplificateurs.merge(convertirEnEffetDePotion(effet.type()), effet.niveau() - 1, Math::max);
            }
        }
        return amplificateurs;
    }

    private void retirerLesEffetsDevenusInutiles(Player joueur, Set<PotionEffectType> effetsVoulus) {
        Set<PotionEffectType> precedents = effetsAccordes.getOrDefault(joueur.getUniqueId(), Set.of());
        for (PotionEffectType effet : precedents) {
            if (!effetsVoulus.contains(effet)) {
                joueur.removePotionEffect(effet);
            }
        }
    }

    private void accorderLesEffets(Player joueur, Map<PotionEffectType, Integer> effetsVoulus) {
        for (Map.Entry<PotionEffectType, Integer> effet : effetsVoulus.entrySet()) {
            if (aucunEffetPlusFortNeEstActif(joueur, effet.getKey(), effet.getValue())) {
                joueur.addPotionEffect(new PotionEffect(effet.getKey(), DUREE_DES_EFFETS_EN_TICKS, effet.getValue(),
                        true, false, false));
            }
        }
    }

    private boolean aucunEffetPlusFortNeEstActif(Player joueur, PotionEffectType type, int amplificateur) {
        PotionEffect existant = joueur.getPotionEffect(type);
        return existant == null || existant.getAmplifier() <= amplificateur;
    }

    private void memoriserLesEffetsAccordes(UUID joueur, Set<PotionEffectType> effets) {
        if (effets.isEmpty()) {
            effetsAccordes.remove(joueur);
        } else {
            effetsAccordes.put(joueur, new HashSet<>(effets));
        }
    }

    private PotionEffectType convertirEnEffetDePotion(TypeDEffet type) {
        return switch (type) {
            case VITESSE -> PotionEffectType.SPEED;
            case RESISTANCE_AU_FEU -> PotionEffectType.FIRE_RESISTANCE;
            case FORCE -> PotionEffectType.STRENGTH;
        };
    }
}

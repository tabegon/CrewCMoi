package fr.crewcmoi.dtplugin.player;

import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class BonusDeVie {

    private static final double POINTS_DE_VIE_PAR_COEUR = 2.0;

    private final NamespacedKey cleDuModificateur;

    public BonusDeVie(Plugin plugin) {
        this.cleDuModificateur = new NamespacedKey(plugin, "coeurs_supplementaires");
    }

    public void appliquer(Player joueur, int coeurs) {
        Attribute attributVie = trouverLAttributDeVie();
        if (attributVie == null) {
            return;
        }

        AttributeInstance vieMaximale = joueur.getAttribute(attributVie);
        if (vieMaximale == null) {
            return;
        }

        double bonusVoulu = Math.max(0, coeurs) * POINTS_DE_VIE_PAR_COEUR;
        Optional<AttributeModifier> modificateurActuel = trouverLeModificateur(vieMaximale);

        if (modificateurActuel.map(AttributeModifier::getAmount).orElse(0.0) != bonusVoulu) {
            remplacerLeModificateur(vieMaximale, modificateurActuel, bonusVoulu);
            limiterLaVieAuMaximum(joueur, vieMaximale);
        }
    }

    public void retirer(Player joueur) {
        appliquer(joueur, 0);
    }

    /*
     * MAX_HEALTH est le nom récent. GENERIC_MAX_HEALTH est utilisé par
     * certaines API plus anciennes. La recherche évite une dépendance
     * directe à l'un des deux noms lors de la compilation.
     */
    private Attribute trouverLAttributDeVie() {
        try {
            return Enum.valueOf(Attribute.class, "MAX_HEALTH");
        } catch (IllegalArgumentException attributRecentAbsent) {
            try {
                return Enum.valueOf(Attribute.class, "GENERIC_MAX_HEALTH");
            } catch (IllegalArgumentException attributAncienAbsent) {
                return null;
            }
        }
    }

    private Optional<AttributeModifier> trouverLeModificateur(AttributeInstance vieMaximale) {
        return vieMaximale.getModifiers().stream()
                .filter(modificateur -> modificateur.getKey().equals(cleDuModificateur))
                .findFirst();
    }

    private void remplacerLeModificateur(AttributeInstance vieMaximale,
                                         Optional<AttributeModifier> actuel,
                                         double bonusVoulu) {
        actuel.ifPresent(vieMaximale::removeModifier);

        if (bonusVoulu > 0) {
            vieMaximale.addTransientModifier(new AttributeModifier(
                    cleDuModificateur,
                    bonusVoulu,
                    AttributeModifier.Operation.ADD_NUMBER
            ));
        }
    }

    private void limiterLaVieAuMaximum(Player joueur, AttributeInstance vieMaximale) {
        double maximum = vieMaximale.getValue();
        if (joueur.getHealth() > maximum) {
            joueur.setHealth(maximum);
        }
    }
}

package fr.crewcmoi.dtplugin.pvp;

import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import org.bukkit.GameMode;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class FiltreDeCibles {

    private final GestionnairePvp pvp;
    private final SuiviDesWardens wardens;
    private final GestionnaireDeConfiance confiance;

    public FiltreDeCibles(GestionnairePvp pvp, SuiviDesWardens wardens, GestionnaireDeConfiance confiance) {
        this.pvp = pvp;
        this.wardens = wardens;
        this.confiance = confiance;
    }

    public boolean cibleValide(Player source, LivingEntity cible) {
        if (cible.isValid() && !cible.getUniqueId().equals(source.getUniqueId()) && !(cible instanceof ArmorStand)) {
            return cibleAutorisee(source, cible);
        }
        return false;
    }

    public boolean cibleHostilePourUneInvocation(Player proprietaire, LivingEntity cible) {
        return cibleValide(proprietaire, cible) && (cible instanceof Player || cible instanceof Monster);
    }

    private boolean cibleAutorisee(Player source, LivingEntity cible) {
        if (cible instanceof Player joueurCible) {
            return pvp.pvpEstActifPour(source.getUniqueId()) && pvp.pvpEstActifPour(joueurCible.getUniqueId())
                    && !confiance.estTrusted(source, joueurCible) && joueurEstAttaquable(joueurCible)
                    && !bouclierBloque(joueurCible, source);
        }
        return !wardens.estUneInvocation(cible);
    }

    private boolean bouclierBloque(Player victime, Player source) {
        if (!victime.isBlocking()) return false;
        Vector direction = victime.getEyeLocation().getDirection().normalize();
        Vector versSource = source.getEyeLocation().toVector().subtract(victime.getEyeLocation().toVector()).normalize();
        return direction.dot(versSource) > 0.0;
    }

    private boolean joueurEstAttaquable(Player joueur) {
        GameMode mode = joueur.getGameMode();
        return mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE;
    }
}

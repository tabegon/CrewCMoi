package fr.crewcmoi.dtplugin.pvp;

import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import org.bukkit.GameMode;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;

public final class FiltreDeCibles {

    private final GestionnairePvp pvp;
    private final SuiviDesWardens wardens;

    public FiltreDeCibles(GestionnairePvp pvp, SuiviDesWardens wardens) {
        this.pvp = pvp;
        this.wardens = wardens;
    }

    public boolean cibleValide(Player source, LivingEntity cible) {
        if (cible.isValid() && !cible.getUniqueId().equals(source.getUniqueId()) && !(cible instanceof ArmorStand)) {
            return cibleAutorisee(cible);
        }
        return false;
    }

    public boolean cibleHostilePourUneInvocation(Player proprietaire, LivingEntity cible) {
        return cibleValide(proprietaire, cible) && (cible instanceof Player || cible instanceof Monster);
    }

    private boolean cibleAutorisee(LivingEntity cible) {
        if (cible instanceof Player joueurCible) {
            return pvp.pvpEstActif() && joueurEstAttaquable(joueurCible);
        }
        return !wardens.estUneInvocation(cible);
    }

    private boolean joueurEstAttaquable(Player joueur) {
        GameMode mode = joueur.getGameMode();
        return mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE;
    }
}

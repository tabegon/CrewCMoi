package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.cooldown.ConversionsDeTemps;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.SuiviDesWardens;
import java.util.Comparator;
import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;

public final class CapaciteInvocationDeWarden implements CapaciteActivable {

    private static final double DISTANCE_DEVANT_LE_JOUEUR = 2.5;
    private static final int HAUTEUR_NECESSAIRE_EN_BLOCS = 3;
    private static final double RAYON_DE_RECHERCHE_DE_CIBLE = 20.0;
    private static final int NIVEAU_DE_COLERE = 150;

    private final ConfigurationCourante configuration;
    private final SuiviDesWardens wardens;
    private final FiltreDeCibles filtre;
    private final EffetsVisuels effets;

    public CapaciteInvocationDeWarden(ConfigurationCourante configuration, SuiviDesWardens wardens,
                                      FiltreDeCibles filtre, EffetsVisuels effets) {
        this.configuration = configuration;
        this.wardens = wardens;
        this.filtre = filtre;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "invocation_de_warden";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT_ACCROUPI;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDInvocation();
    }

    @Override
    public boolean activer(Player joueur) {
        Location lieu = trouverLEmplacementDInvocation(joueur);
        Warden warden = lieu.getWorld().spawn(lieu, Warden.class, nouveauWarden -> nouveauWarden.setPersistent(false));
        long dureeEnTicks = ConversionsDeTemps.secondesEnTicks(parametres().dureeDInvocationEnSecondes());
        wardens.enregistrer(warden, joueur.getUniqueId(), dureeEnTicks);
        designerUneCible(warden, joueur);
        effets.jouerInvocationDuWarden(lieu);
        return true;
    }

    private ParametresArmes.WardenSword parametres() {
        return configuration.parametresDesArmes().wardenSword();
    }

    private Location trouverLEmplacementDInvocation(Player joueur) {
        double lacet = Math.toRadians(joueur.getLocation().getYaw());
        Location candidat = joueur.getLocation().add(
                -Math.sin(lacet) * DISTANCE_DEVANT_LE_JOUEUR, 0.0, Math.cos(lacet) * DISTANCE_DEVANT_LE_JOUEUR);
        if (emplacementEstLibre(candidat)) {
            return candidat;
        }
        return joueur.getLocation();
    }

    private boolean emplacementEstLibre(Location lieu) {
        boolean libre = true;
        for (int hauteur = 0; hauteur < HAUTEUR_NECESSAIRE_EN_BLOCS; hauteur++) {
            libre = libre && lieu.clone().add(0.0, hauteur, 0.0).getBlock().isPassable();
        }
        return libre;
    }

    private void designerUneCible(Warden warden, Player proprietaire) {
        Optional<LivingEntity> cible = proprietaire
                .getNearbyEntities(RAYON_DE_RECHERCHE_DE_CIBLE, RAYON_DE_RECHERCHE_DE_CIBLE, RAYON_DE_RECHERCHE_DE_CIBLE)
                .stream()
                .filter(LivingEntity.class::isInstance)
                .map(LivingEntity.class::cast)
                .filter(candidat -> filtre.cibleHostilePourUneInvocation(proprietaire, candidat))
                .min(Comparator.comparingDouble(candidat -> candidat.getLocation().distanceSquared(proprietaire.getLocation())));
        cible.ifPresent(ennemi -> warden.setAnger(ennemi, NIVEAU_DE_COLERE));
    }
}

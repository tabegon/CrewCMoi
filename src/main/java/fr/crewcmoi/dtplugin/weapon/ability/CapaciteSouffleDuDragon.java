package fr.crewcmoi.dtplugin.weapon.ability;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.config.ParametresArmes;
import fr.crewcmoi.dtplugin.pvp.FiltreDeCibles;
import fr.crewcmoi.dtplugin.weapon.combat.ApplicateurDeDegats;
import fr.crewcmoi.dtplugin.weapon.combat.EffetsVisuels;
import fr.crewcmoi.dtplugin.weapon.combat.ServiceDeRayon;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class CapaciteSouffleDuDragon implements CapaciteActivable {

    private static final long INTERVALLE_ENTRE_LES_IMPULSIONS_EN_TICKS = 10L;
    private static final int IMPULSIONS_PAR_SECONDE = 2;

    private final Plugin plugin;
    private final ConfigurationCourante configuration;
    private final ServiceDeRayon rayon;
    private final FiltreDeCibles filtre;
    private final ApplicateurDeDegats applicateur;
    private final EffetsVisuels effets;

    public CapaciteSouffleDuDragon(Plugin plugin, ConfigurationCourante configuration, ServiceDeRayon rayon,
                                   FiltreDeCibles filtre, ApplicateurDeDegats applicateur, EffetsVisuels effets) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.rayon = rayon;
        this.filtre = filtre;
        this.applicateur = applicateur;
        this.effets = effets;
    }

    @Override
    public String identifiant() {
        return "souffle_du_dragon";
    }

    @Override
    public TypeDeDeclencheur declencheur() {
        return TypeDeDeclencheur.CLIC_DROIT_ACCROUPI;
    }

    @Override
    public int dureeDuCooldownEnSecondes() {
        return parametres().cooldownDuSouffle();
    }

    @Override
    public boolean activer(Player joueur) {
        List<Location> trajet = rayon.parcourir(joueur, parametres().porteeDuSouffle());
        Location centre = trouverLeCentreDeLaZone(joueur, trajet);
        effets.jouerSouffleDuDragon(joueur.getLocation());
        creerLaZoneDeSouffle(joueur, centre);
        return true;
    }

    private ParametresArmes.EnderdragonSword parametres() {
        return configuration.parametresDesArmes().enderdragonSword();
    }

    private Location trouverLeCentreDeLaZone(Player joueur, List<Location> trajet) {
        if (trajet.isEmpty()) {
            return joueur.getEyeLocation();
        }
        return trajet.get(trajet.size() - 1);
    }

    private void creerLaZoneDeSouffle(Player proprietaire, Location centre) {
        AtomicInteger impulsionsRestantes = new AtomicInteger(
                parametres().dureeDuSouffleEnSecondes() * IMPULSIONS_PAR_SECONDE);
        Bukkit.getScheduler().runTaskTimer(plugin,
                tache -> animerLaZone(tache, proprietaire, centre, impulsionsRestantes),
                0L, INTERVALLE_ENTRE_LES_IMPULSIONS_EN_TICKS);
    }

    private void animerLaZone(BukkitTask tache, Player proprietaire, Location centre, AtomicInteger impulsionsRestantes) {
        if (proprietaire.isOnline() && impulsionsRestantes.getAndDecrement() > 0) {
            effets.jouerZoneDeSouffle(centre, parametres().rayonDuSouffle());
            blesserLesCiblesDeLaZone(proprietaire, centre);
        } else {
            tache.cancel();
        }
    }

    private void blesserLesCiblesDeLaZone(Player proprietaire, Location centre) {
        for (LivingEntity cible : centre.getWorld().getNearbyLivingEntities(centre, parametres().rayonDuSouffle())) {
            if (filtre.cibleValide(proprietaire, cible)) {
                applicateur.infliger(cible, parametres().degatsDuSouffle(), proprietaire);
            }
        }
    }
}

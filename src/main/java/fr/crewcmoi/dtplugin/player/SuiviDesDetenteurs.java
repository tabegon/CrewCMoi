package fr.crewcmoi.dtplugin.player;

import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSynchronisee;
import fr.crewcmoi.dtplugin.weapon.ability.RegistreDesCapacites;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class SuiviDesDetenteurs {

    private final Plugin plugin;
    private final ArmesDuJoueur armesDuJoueur;
    private final RegistreDesCrafts registre;
    private final EffetsPermanents effets;
    private final RegistreDesCapacites capacites;
    private final ControleDeDuplication controleDeDuplication;

    public SuiviDesDetenteurs(Plugin plugin, ArmesDuJoueur armesDuJoueur, RegistreDesCrafts registre,
                              EffetsPermanents effets, RegistreDesCapacites capacites,
                              ControleDeDuplication controleDeDuplication) {
        this.plugin = plugin;
        this.armesDuJoueur = armesDuJoueur;
        this.registre = registre;
        this.effets = effets;
        this.capacites = capacites;
        this.controleDeDuplication = controleDeDuplication;
    }

    public void actualiserTousLesJoueurs() {
        Collection<? extends Player> joueurs = Bukkit.getOnlinePlayers();
        controleDeDuplication.supprimerLesDuplicatas(joueurs);
        for (Player joueur : joueurs) {
            actualiser(joueur);
        }
    }

    public void actualiser(Player joueur) {
        List<ArmePossedee> possedees = armesDuJoueur.armesPossedees(joueur);
        effets.appliquer(joueur, identifiantsDes(possedees));
        synchroniserLesCapacites(joueur, possedees);
        mettreAJourLesDetenteurs(joueur, identifiantsDes(possedees));
    }

    public void planifierUneActualisation(Player joueur) {
        Bukkit.getScheduler().runTask(plugin, () -> actualiserSiEnLigne(joueur));
    }

    private void actualiserSiEnLigne(Player joueur) {
        if (joueur.isOnline()) {
            actualiser(joueur);
        }
    }

    private Set<IdentifiantArme> identifiantsDes(List<ArmePossedee> possedees) {
        Set<IdentifiantArme> identifiants = EnumSet.noneOf(IdentifiantArme.class);
        for (ArmePossedee arme : possedees) {
            identifiants.add(arme.identifiant());
        }
        return identifiants;
    }

    private void synchroniserLesCapacites(Player joueur, List<ArmePossedee> possedees) {
        for (Map.Entry<IdentifiantArme, List<CapaciteSynchronisee>> entree : capacites.toutesLesSynchronisees().entrySet()) {
            Optional<ArmePossedee> arme = possedees.stream()
                    .filter(possedee -> possedee.identifiant() == entree.getKey())
                    .findFirst();
            for (CapaciteSynchronisee capacite : entree.getValue()) {
                capacite.synchroniser(joueur, arme);
            }
        }
    }

    private void mettreAJourLesDetenteurs(Player joueur, Set<IdentifiantArme> possedees) {
        UUID identifiantDuJoueur = joueur.getUniqueId();
        for (IdentifiantArme arme : IdentifiantArme.values()) {
            if (possedees.contains(arme)) {
                registre.definirDetenteur(arme, identifiantDuJoueur);
            } else if (registre.recupererDetenteur(arme).filter(identifiantDuJoueur::equals).isPresent()) {
                registre.definirDetenteur(arme, null);
            }
        }
    }
}

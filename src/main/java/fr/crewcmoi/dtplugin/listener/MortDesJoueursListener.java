package fr.crewcmoi.dtplugin.listener;

import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import fr.crewcmoi.dtplugin.player.ArmesDuJoueur;
import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSurElimination;
import fr.crewcmoi.dtplugin.weapon.ability.CapaciteSurMortDuDetenteur;
import fr.crewcmoi.dtplugin.weapon.ability.RegistreDesCapacites;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class MortDesJoueursListener implements Listener {

    private final ArmesDuJoueur armesDuJoueur;
    private final GestionnaireArmes armes;
    private final RegistreDesCapacites capacites;
    private final RegistreDesCrafts registre;

    public MortDesJoueursListener(ArmesDuJoueur armesDuJoueur, GestionnaireArmes armes, RegistreDesCapacites capacites,
                                  RegistreDesCrafts registre) {
        this.armesDuJoueur = armesDuJoueur;
        this.armes = armes;
        this.capacites = capacites;
        this.registre = registre;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void quandUnJoueurMeurt(PlayerDeathEvent evenement) {
        Player victime = evenement.getEntity();
        crediterLEliminationAuTueur(victime);
        traiterLesArmesLacheesParLaVictime(victime, evenement.getDrops());
    }

    private void crediterLEliminationAuTueur(Player victime) {
        Player tueur = victime.getKiller();
        if (tueur != null) {
            armesDuJoueur.armeEnMainPrincipale(tueur)
                    .ifPresent(arme -> notifierLesCapacitesDElimination(arme, tueur, victime));
        }
    }

    private void notifierLesCapacitesDElimination(ArmePossedee arme, Player tueur, Player victime) {
        for (CapaciteSurElimination capacite : capacites.surEliminationDe(arme.identifiant())) {
            capacite.apresUneElimination(tueur, victime);
        }
    }

    private void traiterLesArmesLacheesParLaVictime(Player victime, List<ItemStack> objetsLaches) {
        for (int indice = 0; indice < objetsLaches.size(); indice++) {
            Optional<ArmePossedee> arme = armes.identifier(objetsLaches.get(indice), indice);
            if (arme.isPresent()) {
                notifierLesCapacitesDeMort(victime, objetsLaches, arme.get());
                registre.definirDetenteur(arme.get().identifiant(), null);
            }
        }
    }

    private void notifierLesCapacitesDeMort(Player victime, List<ItemStack> objetsLaches, ArmePossedee arme) {
        for (CapaciteSurMortDuDetenteur capacite : capacites.surMortDuDetenteurDe(arme.identifiant())) {
            capacite.quandLeDetenteurMeurt(victime, objetsLaches, arme);
        }
    }
}

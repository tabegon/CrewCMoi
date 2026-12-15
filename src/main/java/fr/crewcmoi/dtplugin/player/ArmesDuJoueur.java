package fr.crewcmoi.dtplugin.player;

import fr.crewcmoi.dtplugin.weapon.ArmePossedee;
import fr.crewcmoi.dtplugin.weapon.GestionnaireArmes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class ArmesDuJoueur {

    private final GestionnaireArmes armes;

    public ArmesDuJoueur(GestionnaireArmes armes) {
        this.armes = armes;
    }

    public List<ArmePossedee> armesPossedees(Player joueur) {
        ItemStack[] contenu = joueur.getInventory().getContents();
        List<ArmePossedee> possedees = new ArrayList<>();
        for (int emplacement = 0; emplacement < contenu.length; emplacement++) {
            armes.identifier(contenu[emplacement], emplacement).ifPresent(possedees::add);
        }
        return possedees;
    }

    public Optional<ArmePossedee> armeEnMainPrincipale(Player joueur) {
        PlayerInventory inventaire = joueur.getInventory();
        return armes.identifier(inventaire.getItemInMainHand(), inventaire.getHeldItemSlot());
    }
}

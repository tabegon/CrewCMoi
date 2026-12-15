package fr.crewcmoi.dtplugin.craft;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.message.CleDeMessage;
import fr.crewcmoi.dtplugin.message.GestionnaireDeMessages;
import fr.crewcmoi.dtplugin.weapon.Arme;
import fr.crewcmoi.dtplugin.weapon.FabriqueDItemsDArmes;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import fr.crewcmoi.dtplugin.weapon.MarqueurDArme;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

public final class ServiceDeCraft {

    private final ConfigurationCourante configuration;
    private final RegistreDesCrafts registre;
    private final ValidateurDeCraft validateur;
    private final FabriqueDItemsDArmes fabrique;
    private final MarqueurDArme marqueur;
    private final AnalyseurDeTetes analyseurDeTetes;
    private final GestionnaireDeMessages messages;
    private final Logger journal;

    public ServiceDeCraft(ConfigurationCourante configuration, RegistreDesCrafts registre, ValidateurDeCraft validateur,
                          FabriqueDItemsDArmes fabrique, MarqueurDArme marqueur, AnalyseurDeTetes analyseurDeTetes,
                          GestionnaireDeMessages messages, Logger journal) {
        this.configuration = configuration;
        this.registre = registre;
        this.validateur = validateur;
        this.fabrique = fabrique;
        this.marqueur = marqueur;
        this.analyseurDeTetes = analyseurDeTetes;
        this.messages = messages;
        this.journal = journal;
    }

    public void proposerLeResultat(Player joueur, CraftingInventory inventaire, IdentifiantArme arme) {
        VerdictDeCraft verdict = validateur.valider(joueur, arme, inventaire.getMatrix());
        if (verdict == VerdictDeCraft.AUTORISE) {
            inventaire.setResult(fabrique.creerItem(configuration.arme(arme), UUID.randomUUID()));
        } else {
            inventaire.setResult(null);
            informerDansLaBarreDAction(joueur, arme, verdict);
        }
    }

    public boolean accepterLeCraft(Player joueur, IdentifiantArme arme, ItemStack resultat, ItemStack[] grille) {
        VerdictDeCraft verdict = validateur.valider(joueur, arme, grille);
        if (verdict == VerdictDeCraft.AUTORISE) {
            return enregistrerLeCraft(joueur, arme, resultat, grille);
        }
        messages.envoyer(joueur, messageDuRefus(verdict), variablesDeLArme(arme));
        return false;
    }

    private boolean enregistrerLeCraft(Player joueur, IdentifiantArme arme, ItemStack resultat, ItemStack[] grille) {
        Optional<UUID> instance = marqueur.lireInstance(resultat);
        if (instance.isPresent()) {
            EnregistrementDeCraft enregistrement = new EnregistrementDeCraft(arme, instance.get(), joueur.getUniqueId(),
                    joueur.getName(), System.currentTimeMillis(), joueur.getUniqueId());
            return conclureLEnregistrement(joueur, arme, registre.enregistrerLeCraft(enregistrement), grille);
        }
        messages.envoyer(joueur, CleDeMessage.CRAFT_REFUSE, variablesDeLArme(arme));
        return false;
    }

    private boolean conclureLEnregistrement(Player joueur, IdentifiantArme arme, ResultatDeCraft resultat,
                                            ItemStack[] grille) {
        Map<String, String> variables = variablesDeLArme(arme);
        if (resultat == ResultatDeCraft.ENREGISTRE) {
            journaliserLesTetesConsommees(joueur, arme, grille);
            messages.envoyer(joueur, CleDeMessage.CRAFT_REUSSI, variables);
            messages.diffuser(CleDeMessage.CRAFT_ANNONCE, Map.of("joueur", joueur.getName(), "arme", variables.get("arme")));
            return true;
        }
        if (resultat == ResultatDeCraft.DEJA_FABRIQUEE) {
            messages.envoyer(joueur, CleDeMessage.CRAFT_ARME_DEJA_FABRIQUEE, variables);
        } else {
            messages.envoyer(joueur, CleDeMessage.CRAFT_ERREUR_DE_SAUVEGARDE, variables);
        }
        return false;
    }

    private void journaliserLesTetesConsommees(Player joueur, IdentifiantArme arme, ItemStack[] grille) {
        Map<CategorieDeTete, Integer> categories = new EnumMap<>(CategorieDeTete.class);
        for (ItemStack item : grille) {
            if (analyseurDeTetes.estUneTeteDeJoueur(item)) {
                categories.merge(analyseurDeTetes.categorieDe(item), 1, Integer::sum);
            }
        }
        journal.info("Craft de " + arme.cleTechnique() + " par " + joueur.getName() + " ; têtes consommées : " + categories);
    }

    private void informerDansLaBarreDAction(Player joueur, IdentifiantArme arme, VerdictDeCraft verdict) {
        if (verdict != VerdictDeCraft.INGREDIENTS_INCORRECTS) {
            messages.envoyerDansLaBarreDAction(joueur, messageDuRefus(verdict), variablesDeLArme(arme));
        }
    }

    private CleDeMessage messageDuRefus(VerdictDeCraft verdict) {
        return switch (verdict) {
            case DEJA_FABRIQUEE -> CleDeMessage.CRAFT_ARME_DEJA_FABRIQUEE;
            case ENVIRONNEMENT_INTERDIT -> CleDeMessage.CRAFT_ENVIRONNEMENT_INTERDIT;
            case INGREDIENT_LEGENDAIRE -> CleDeMessage.CRAFT_INGREDIENT_LEGENDAIRE;
            case INGREDIENTS_INCORRECTS, AUTORISE -> CleDeMessage.CRAFT_REFUSE;
        };
    }

    private Map<String, String> variablesDeLArme(IdentifiantArme arme) {
        Arme definition = configuration.arme(arme);
        String environnement = configuration.recettes().get(arme).environnementRequis();
        return Map.of("arme", definition.nom() + "<reset>", "environnement", environnement);
    }
}

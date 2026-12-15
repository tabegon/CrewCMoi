package fr.crewcmoi.dtplugin.weapon;

import fr.crewcmoi.dtplugin.config.ConfigurationCourante;
import fr.crewcmoi.dtplugin.craft.RegistreDesCrafts;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public final class GestionnaireArmes {

    private static final int AUCUN_EMPLACEMENT = -1;

    private final ConfigurationCourante configuration;
    private final MarqueurDArme marqueur;
    private final RegistreDesCrafts registre;

    public GestionnaireArmes(ConfigurationCourante configuration, MarqueurDArme marqueur, RegistreDesCrafts registre) {
        this.configuration = configuration;
        this.marqueur = marqueur;
        this.registre = registre;
    }

    public Arme recupererArme(IdentifiantArme identifiant) {
        return configuration.arme(identifiant);
    }

    public Optional<ArmePossedee> identifier(ItemStack item, int emplacement) {
        Optional<IdentifiantArme> identifiant = marqueur.lireIdentifiant(item);
        Optional<UUID> instance = marqueur.lireInstance(item);
        if (identifiant.isPresent() && instance.isPresent()) {
            return construireSiLInstanceEstEnregistree(identifiant.get(), instance.get(), item, emplacement);
        }
        return Optional.empty();
    }

    public Optional<ArmePossedee> identifier(ItemStack item) {
        return identifier(item, AUCUN_EMPLACEMENT);
    }

    public boolean estUneArmeNonReconnue(ItemStack item) {
        return marqueur.possedeUneMarque(item) && identifier(item).isEmpty();
    }

    private Optional<ArmePossedee> construireSiLInstanceEstEnregistree(IdentifiantArme identifiant, UUID instance,
                                                                       ItemStack item, int emplacement) {
        if (registre.instanceEstCelleDeLArme(identifiant, instance) || marqueur.estUnDonAdministrateur(item)) {
            return Optional.of(new ArmePossedee(recupererArme(identifiant), instance, item, emplacement));
        }
        return Optional.empty();
    }
}

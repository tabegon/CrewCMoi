package fr.crewcmoi.dtplugin.config;

import fr.crewcmoi.dtplugin.craft.RecetteDArme;
import fr.crewcmoi.dtplugin.message.CatalogueDeMessages;
import fr.crewcmoi.dtplugin.weapon.Arme;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Map;

public record ConfigurationChargee(
        ParametresPlugin parametres,
        Map<IdentifiantArme, Arme> armes,
        Map<IdentifiantArme, RecetteDArme> recettes,
        CatalogueDeMessages messages) {
}

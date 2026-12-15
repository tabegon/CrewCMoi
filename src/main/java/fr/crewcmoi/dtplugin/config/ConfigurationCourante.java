package fr.crewcmoi.dtplugin.config;

import fr.crewcmoi.dtplugin.craft.RecetteDArme;
import fr.crewcmoi.dtplugin.message.CatalogueDeMessages;
import fr.crewcmoi.dtplugin.weapon.Arme;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.util.Map;

public final class ConfigurationCourante {

    private volatile ConfigurationChargee courante;

    public ConfigurationCourante(ConfigurationChargee initiale) {
        this.courante = initiale;
    }

    public void remplacer(ConfigurationChargee nouvelle) {
        this.courante = nouvelle;
    }

    public ParametresPlugin parametres() {
        return courante.parametres();
    }

    public ParametresArmes parametresDesArmes() {
        return courante.parametres().armes();
    }

    public Arme arme(IdentifiantArme identifiant) {
        return courante.armes().get(identifiant);
    }

    public Map<IdentifiantArme, Arme> armes() {
        return courante.armes();
    }

    public Map<IdentifiantArme, RecetteDArme> recettes() {
        return courante.recettes();
    }

    public CatalogueDeMessages messages() {
        return courante.messages();
    }
}

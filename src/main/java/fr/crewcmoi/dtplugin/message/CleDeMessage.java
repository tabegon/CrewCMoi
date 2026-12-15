package fr.crewcmoi.dtplugin.message;

public enum CleDeMessage {
    CRAFT_REUSSI("craft.reussi"),
    CRAFT_ANNONCE("craft.annonce"),
    CRAFT_REFUSE("craft.refuse"),
    CRAFT_ARME_DEJA_FABRIQUEE("craft.arme-deja-fabriquee"),
    CRAFT_ENVIRONNEMENT_INTERDIT("craft.environnement-interdit"),
    CRAFT_INGREDIENT_LEGENDAIRE("craft.ingredient-legendaire"),
    CRAFT_ERREUR_DE_SAUVEGARDE("craft.erreur-de-sauvegarde"),
    COOLDOWN_ACTIF("cooldown.actif"),
    CAPACITE_ACTIVEE("capacite.activee"),
    PVP_DESACTIVE("pvp.desactive"),
    PVP_ACTIVE("pvp.active"),
    PERMISSION_INSUFFISANTE("permission.insuffisante"),
    ARME_INCONNUE("arme.inconnue"),
    CONFIGURATION_ERREUR("configuration.erreur"),
    DUPLICATION_DETECTEE("duplication.detectee"),
    COMMANDE_INCONNUE("commande.inconnue"),
    AIDE_TITRE("aide.titre"),
    AIDE_HELP("aide.help"),
    AIDE_RELOAD("aide.reload"),
    AIDE_STATUS("aide.status"),
    AIDE_START("aide.start"),
    AIDE_GIVE("aide.give"),
    DON_REUSSI("don.reussi"),
    DON_INGREDIENTS_REUSSIS("don.ingredients-reussis"),
    DON_DEJA_FABRIQUEE("don.deja-fabriquee"),
    DON_INVENTAIRE_PLEIN("don.inventaire-plein"),
    DON_ERREUR_DE_SAUVEGARDE("don.erreur-de-sauvegarde"),
    DON_ARME_INCONNUE("don.arme-inconnue"),
    DON_JOUEUR_INTROUVABLE("don.joueur-introuvable"),
    RELOAD_REUSSI("reload.reussi"),
    EVENEMENT_DEMARRE("evenement.demarre"),
    EVENEMENT_DEJA_DEMARRE("evenement.deja-demarre"),
    EVENEMENT_ERREUR_DE_SAUVEGARDE("evenement.erreur-de-sauvegarde"),
    STATUS_TITRE("status.titre"),
    STATUS_EVENEMENT("status.evenement"),
    STATUS_PVP("status.pvp"),
    STATUS_TEMPS_AVANT_PVP("status.temps-avant-pvp"),
    STATUS_TEMPS_AVANT_FIN("status.temps-avant-fin"),
    STATUS_ARMES_CRAFTEES("status.armes-craftees"),
    STATUS_ARMES_DISPONIBLES("status.armes-disponibles"),
    PHASE_NON_DEMARRE("phase.non-demarre"),
    PHASE_PVP_DESACTIVE("phase.pvp-desactive"),
    PHASE_PVP_ACTIF("phase.pvp-actif"),
    PHASE_TERMINE("phase.termine"),
    PVP_ETAT_ACTIF("pvp-etat.actif"),
    PVP_ETAT_INACTIF("pvp-etat.inactif");

    private final String cheminDansLeFichier;

    CleDeMessage(String cheminDansLeFichier) {
        this.cheminDansLeFichier = cheminDansLeFichier;
    }

    public String cheminDansLeFichier() {
        return cheminDansLeFichier;
    }
}

package fr.crewcmoi.dtplugin.persistence;

import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DepotDesDonneesDArmes {

    private final ConnexionSqlite connexion;

    public DepotDesDonneesDArmes(ConnexionSqlite connexion) {
        this.connexion = connexion;
    }

    public Map<String, Integer> chargerToutes() {
        String requete = "SELECT arme_id, cle, valeur FROM donnees_armes";
        Map<String, Integer> valeurs = new LinkedHashMap<>();
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete);
                 ResultSet resultats = preparation.executeQuery()) {
                while (resultats.next()) {
                    valeurs.put(resultats.getString("arme_id") + "/" + resultats.getString("cle"),
                            resultats.getInt("valeur"));
                }
                return valeurs;
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Lecture des données d'armes impossible", erreur);
            }
        }
    }

    public void ecrire(IdentifiantArme arme, String cle, int valeur) {
        String requete = "INSERT INTO donnees_armes (arme_id, cle, valeur) VALUES (?, ?, ?) "
                + "ON CONFLICT(arme_id, cle) DO UPDATE SET valeur = excluded.valeur";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete)) {
                preparation.setString(1, arme.cleTechnique());
                preparation.setString(2, cle);
                preparation.setInt(3, valeur);
                preparation.executeUpdate();
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Écriture de la donnée " + cle + " impossible pour " + arme, erreur);
            }
        }
    }
}

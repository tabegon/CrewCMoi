package fr.crewcmoi.dtplugin.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class DepotDeLEvenement {

    private final ConnexionSqlite connexion;

    public DepotDeLEvenement(ConnexionSqlite connexion) {
        this.connexion = connexion;
    }

    public Optional<String> lire(String cle) {
        String requete = "SELECT valeur FROM evenement WHERE cle = ?";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete)) {
                preparation.setString(1, cle);
                try (ResultSet resultats = preparation.executeQuery()) {
                    return lirePremiereValeur(resultats);
                }
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Lecture de la clé d'événement impossible : " + cle, erreur);
            }
        }
    }

    public void ecrire(String cle, String valeur) {
        String requete = "INSERT INTO evenement (cle, valeur) VALUES (?, ?) "
                + "ON CONFLICT(cle) DO UPDATE SET valeur = excluded.valeur";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete)) {
                preparation.setString(1, cle);
                preparation.setString(2, valeur);
                preparation.executeUpdate();
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Écriture de la clé d'événement impossible : " + cle, erreur);
            }
        }
    }

    private Optional<String> lirePremiereValeur(ResultSet resultats) throws SQLException {
        if (resultats.next()) {
            return Optional.of(resultats.getString("valeur"));
        }
        return Optional.empty();
    }
}

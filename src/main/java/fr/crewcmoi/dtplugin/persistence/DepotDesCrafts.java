package fr.crewcmoi.dtplugin.persistence;

import fr.crewcmoi.dtplugin.craft.EnregistrementDeCraft;
import fr.crewcmoi.dtplugin.craft.StockageDesCrafts;
import fr.crewcmoi.dtplugin.weapon.IdentifiantArme;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class DepotDesCrafts implements StockageDesCrafts {

    private final ConnexionSqlite connexion;

    public DepotDesCrafts(ConnexionSqlite connexion) {
        this.connexion = connexion;
    }

    @Override
    public List<EnregistrementDeCraft> chargerTous() {
        String requete = "SELECT arme_id, instance_id, createur_uuid, createur_nom, date_craft, detenteur_uuid "
                + "FROM armes_craftees";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete);
                 ResultSet resultats = preparation.executeQuery()) {
                return lireLesEnregistrements(resultats);
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Lecture des armes craftées impossible", erreur);
            }
        }
    }

    @Override
    public boolean insererSiAbsent(EnregistrementDeCraft enregistrement) {
        String requete = "INSERT OR IGNORE INTO armes_craftees "
                + "(arme_id, instance_id, createur_uuid, createur_nom, date_craft, detenteur_uuid) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete)) {
                preparation.setString(1, enregistrement.arme().cleTechnique());
                preparation.setString(2, enregistrement.instance().toString());
                preparation.setString(3, enregistrement.createur().toString());
                preparation.setString(4, enregistrement.nomDuCreateur());
                preparation.setLong(5, enregistrement.dateEnMillis());
                renseignerLeDetenteur(preparation, 6, enregistrement.detenteur());
                return preparation.executeUpdate() == 1;
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Insertion du craft impossible : " + enregistrement.arme(), erreur);
            }
        }
    }

    @Override
    public void mettreAJourDetenteur(IdentifiantArme arme, UUID detenteur) {
        String requete = "UPDATE armes_craftees SET detenteur_uuid = ? WHERE arme_id = ?";
        synchronized (connexion) {
            try (PreparedStatement preparation = connexion.obtenir().prepareStatement(requete)) {
                renseignerLeDetenteur(preparation, 1, detenteur);
                preparation.setString(2, arme.cleTechnique());
                preparation.executeUpdate();
            } catch (SQLException erreur) {
                throw new ErreurDeStockage("Mise à jour du détenteur impossible : " + arme, erreur);
            }
        }
    }

    private void renseignerLeDetenteur(PreparedStatement preparation, int position, UUID detenteur)
            throws SQLException {
        if (detenteur != null) {
            preparation.setString(position, detenteur.toString());
        } else {
            preparation.setNull(position, Types.VARCHAR);
        }
    }

    private List<EnregistrementDeCraft> lireLesEnregistrements(ResultSet resultats) throws SQLException {
        List<EnregistrementDeCraft> enregistrements = new ArrayList<>();
        while (resultats.next()) {
            enregistrements.add(lireUnEnregistrement(resultats));
        }
        return enregistrements;
    }

    private EnregistrementDeCraft lireUnEnregistrement(ResultSet resultats) throws SQLException {
        String cleDeLArme = resultats.getString("arme_id");
        IdentifiantArme arme = IdentifiantArme.depuisCleTechnique(cleDeLArme)
                .orElseThrow(() -> new ErreurDeStockage("Arme inconnue dans la base : " + cleDeLArme, null));
        String detenteur = resultats.getString("detenteur_uuid");
        return new EnregistrementDeCraft(
                arme,
                UUID.fromString(resultats.getString("instance_id")),
                UUID.fromString(resultats.getString("createur_uuid")),
                resultats.getString("createur_nom"),
                resultats.getLong("date_craft"),
                detenteur != null ? UUID.fromString(detenteur) : null);
    }
}

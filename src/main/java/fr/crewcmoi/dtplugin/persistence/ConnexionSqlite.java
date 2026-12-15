package fr.crewcmoi.dtplugin.persistence;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConnexionSqlite implements AutoCloseable {

    private static final int DELAI_D_ATTENTE_EN_MILLISECONDES = 5000;

    private final Connection connexion;

    public ConnexionSqlite(Path fichier) {
        chargerLePiloteSqlite();
        try {
            connexion = DriverManager.getConnection("jdbc:sqlite:" + fichier.toAbsolutePath());
            configurerLaConnexion();
            creerLesTables();
        } catch (SQLException erreur) {
            throw new ErreurDeStockage("Ouverture de la base SQLite impossible : " + fichier, erreur);
        }
    }

    public Connection obtenir() {
        return connexion;
    }

    @Override
    public void close() {
        try {
            connexion.close();
        } catch (SQLException erreur) {
            throw new ErreurDeStockage("Fermeture de la base SQLite impossible", erreur);
        }
    }

    private void chargerLePiloteSqlite() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException erreur) {
            throw new ErreurDeStockage("Pilote SQLite introuvable : le serveur doit fournir org.sqlite.JDBC", erreur);
        }
    }

    private void configurerLaConnexion() throws SQLException {
        try (Statement instruction = connexion.createStatement()) {
            instruction.execute("PRAGMA journal_mode=WAL");
            instruction.execute("PRAGMA synchronous=NORMAL");
            instruction.execute("PRAGMA busy_timeout=" + DELAI_D_ATTENTE_EN_MILLISECONDES);
        }
    }

    private void creerLesTables() throws SQLException {
        try (Statement instruction = connexion.createStatement()) {
            instruction.execute("CREATE TABLE IF NOT EXISTS armes_craftees ("
                    + "arme_id TEXT PRIMARY KEY, "
                    + "instance_id TEXT NOT NULL, "
                    + "createur_uuid TEXT NOT NULL, "
                    + "createur_nom TEXT NOT NULL, "
                    + "date_craft INTEGER NOT NULL, "
                    + "detenteur_uuid TEXT)");
            instruction.execute("CREATE TABLE IF NOT EXISTS donnees_armes ("
                    + "arme_id TEXT NOT NULL, "
                    + "cle TEXT NOT NULL, "
                    + "valeur INTEGER NOT NULL, "
                    + "PRIMARY KEY (arme_id, cle))");
            instruction.execute("CREATE TABLE IF NOT EXISTS evenement ("
                    + "cle TEXT PRIMARY KEY, "
                    + "valeur TEXT NOT NULL)");
        }
    }
}

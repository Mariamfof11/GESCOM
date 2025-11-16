// src/main/java/ism/mae/config/Database.java
package ism.mae.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    // Constantes de connexion (À adapter à votre configuration WAMP/MySQL)
    private static final String URL = "jdbc:mysql://localhost:3306/gescom_java";
    private static final String USER = "root"; // Utilisateur par défaut de WAMP
    private static final String PASSWORD = ""; // Mot de passe par défaut de WAMP

    // Instance unique de la connexion (Singleton)
    private static Connection connection = null;

    /**
     * Initialisation statique du Driver JDBC.
     * Cette tâche n'est exécutée qu'une seule fois au chargement de la classe.
     */
    static {
        try {
            // Charger le Driver JDBC
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver JDBC chargé avec succès.");
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur: Le Driver JDBC MySQL est introuvable.");
            e.printStackTrace();
            // Quitter l'application si le driver n'est pas trouvé, car la BDD est
            // essentielle
            System.exit(1);
        }
    }

    /**
     * Fournit l'instance unique de la connexion à la base de données.
     * 
     * @return L'objet Connection actif.
     * @throws SQLException Si une erreur de connexion survient.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            // Créer une nouvelle connexion si elle n'existe pas ou si elle est fermée
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    /**
     * Ferme proprement la connexion à la base de données (appelée une seule fois à
     * la fin de Main.java).
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Connexion BDD fermée.");
                }
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture de la connexion BDD: " + e.getMessage());
            }
        }
    }
}
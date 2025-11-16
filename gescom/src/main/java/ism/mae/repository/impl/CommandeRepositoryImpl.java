// src/main/java/ism/mae/repository/impl/CommandeRepositoryImpl.java
package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.Commande;
import ism.mae.entity.LigneCommande;
import ism.mae.entity.Produit;
import ism.mae.repository.CommandeRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommandeRepositoryImpl implements CommandeRepository {
    
    @Override
    public Commande insertCommande(Commande commande) {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            // 1. Démarrer la transaction : Désactiver l'auto-commit
            conn.setAutoCommit(false); 

            // a) INSERT dans la table commandes
            final String SQL_INSERT_CMD = "INSERT INTO commandes (dateCommande, montantTotal) VALUES (?, ?)";
            try (PreparedStatement psCmd = conn.prepareStatement(SQL_INSERT_CMD, Statement.RETURN_GENERATED_KEYS)) {
                
                java.sql.Date sqlDate = java.sql.Date.valueOf(commande.getDateCommande());
                
                psCmd.setDate(1, sqlDate);
                psCmd.setDouble(2, commande.getMontantTotal());
                psCmd.executeUpdate();

                try (ResultSet rs = psCmd.getGeneratedKeys()) {
                    if (rs.next()) {
                        commande.setId(rs.getInt(1));
                    }
                }
            }

            // b) Boucle sur les lignes pour INSERT et UPDATE Stock
            final String SQL_INSERT_LIGNE = "INSERT INTO ligne_commandes (quantite, prixUnitaire, commande_id, produit_id) VALUES (?, ?, ?, ?)";
            // Utiliser une requête soustractive pour garantir l'intégrité même si le stock est touché entretemps
            final String SQL_UPDATE_STOCK = "UPDATE produits SET qteStock = qteStock - ? WHERE id = ?"; 

            for (LigneCommande ligne : commande.getLignes()) {
                // INSERT Ligne de Commande
                try (PreparedStatement psLigne = conn.prepareStatement(SQL_INSERT_LIGNE)) {
                    psLigne.setDouble(1, ligne.getQuantite());
                    psLigne.setDouble(2, ligne.getPrixUnitaire());
                    psLigne.setInt(3, commande.getId());
                    psLigne.setInt(4, ligne.getProduit().getId());
                    psLigne.executeUpdate();
                }

                // UPDATE Stock (Décrémentation)
                try (PreparedStatement psStock = conn.prepareStatement(SQL_UPDATE_STOCK)) {
                    psStock.setDouble(1, ligne.getQuantite());
                    psStock.setInt(2, ligne.getProduit().getId());
                    psStock.executeUpdate();
                }
            }

            // 2. Valider la transaction (COMMIT)
            conn.commit(); 
            return commande;

        } catch (SQLException e) {
            // 3. Annuler la transaction (ROLLBACK)
            if (conn != null) {
                try {
                    System.err.println("Transaction Commande annulée (Rollback) due à une erreur SQL!");
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Erreur grave lors du rollback: " + rollbackEx.getMessage());
                }
            }
            e.printStackTrace();
            return null; // Échec de l'insertion
            
        } finally {
            // 4. Réactiver l'auto-commit
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public List<Commande> findAllCommandes() {
        List<Commande> commandes = new ArrayList<>();
        final String SQL_FIND_ALL = "SELECT id, dateCommande, montantTotal FROM commandes ORDER BY dateCommande DESC";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Commande cmd = Commande.builder()
                        .id(rs.getInt("id"))
                        .dateCommande(rs.getDate("dateCommande").toLocalDate())
                        .montantTotal(rs.getDouble("montantTotal"))
                        .build();
                commandes.add(cmd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return commandes;
    }

    @Override
    public Optional<Commande> findById(int commandeId) {
        Commande commande = null;
        // Jointure pour récupérer la commande et toutes ses lignes
        final String SQL_FIND_CMD_AND_LIGNES = "SELECT c.id AS cmd_id, c.dateCommande, c.montantTotal, " +
                "lc.id AS lc_id, lc.quantite, lc.prixUnitaire, lc.produit_id " +
                "FROM commandes c JOIN ligne_commandes lc ON c.id = lc.commande_id " +
                "WHERE c.id = ?";
                
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_CMD_AND_LIGNES)) {
            
            ps.setInt(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (commande == null) {
                        commande = Commande.builder()
                                .id(rs.getInt("cmd_id"))
                                .dateCommande(rs.getDate("dateCommande").toLocalDate())
                                .montantTotal(rs.getDouble("montantTotal"))
                                .build();
                    }
                    
                    // On crée un Produit avec juste l'ID pour le moment.
                    // La couche Service hydratera potentiellement le reste des détails (nom, catégorie, etc.).
                    Produit produitPartiel = Produit.builder().id(rs.getInt("produit_id")).build();

                    LigneCommande ligne = LigneCommande.builder()
                            .id(rs.getInt("lc_id"))
                            .quantite(rs.getDouble("quantite"))
                            .prixUnitaire(rs.getDouble("prixUnitaire"))
                            .produit(produitPartiel) 
                            .build();
                            
                    commande.getLignes().add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
        
        return Optional.ofNullable(commande);
    }
}
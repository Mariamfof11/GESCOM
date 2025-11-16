// src/main/java/ism/mae/repository/impl/ProduitRepositoryImpl.java
package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.repository.ProduitRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitRepositoryImpl implements ProduitRepository {

    // Requête SELECT commune utilisant un JOIN pour hydrater la Catégorie et des alias clairs.
    private final String SQL_SELECT_ALL = "SELECT p.id AS p_id, p.name AS p_name, p.qteStock AS p_qteStock, p.pu AS p_pu, " +
            "c.id AS cat_id, c.name AS cat_name FROM produits p LEFT JOIN categories c ON p.categorie_id = c.id";

    // Fonction d'aide pour mapper le ResultSet sur l'objet Produit
    private Produit mapResultSetToProduit(ResultSet rs) throws SQLException {
        // Hydratation de la Catégorie
        Categorie categorie = Categorie.builder()
                .id(rs.getInt("cat_id"))
                // Gère le cas où categorie_id est NULL (LEFT JOIN)
                .name(rs.getString("cat_name") != null ? rs.getString("cat_name") : "N/A") 
                .build();

        return Produit.builder()
                .id(rs.getInt("p_id"))
                .name(rs.getString("p_name"))
                .qteStock(rs.getDouble("p_qteStock"))
                .pu(rs.getDouble("p_pu"))
                .categorie(categorie)
                .build();
    }


    @Override
    public Produit insertProduit(Produit produit) {
        final String SQL_INSERT = "INSERT INTO produits (name, qteStock, pu, categorie_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, produit.getName());
            ps.setDouble(2, produit.getQteStock());
            ps.setDouble(3, produit.getPu());
            ps.setInt(4, produit.getCategorie().getId());

            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produit;
    }

    @Override
    public List<Produit> findAllProduits() {
        List<Produit> produits = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(mapResultSetToProduit(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produits;
    }
    
    @Override
    public List<Produit> findProduitsByCategorieId(int categorieId) {
        List<Produit> produits = new ArrayList<>();
        final String SQL_FILTER = SQL_SELECT_ALL + " WHERE p.categorie_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FILTER)) {

            ps.setInt(1, categorieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapResultSetToProduit(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produits;
    }

    @Override
    public Optional<Produit> findById(int id) {
        final String SQL_FIND_ID = SQL_SELECT_ALL + " WHERE p.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ID)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduit(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
    
    @Override
    public Produit updateStock(Produit produit) {
        // Ceci sera appelé par CommandeRepositoryImpl dans une transaction
        final String SQL_UPDATE_STOCK = "UPDATE produits SET qteStock = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STOCK)) {
            
            ps.setDouble(1, produit.getQteStock());
            ps.setInt(2, produit.getId());
            ps.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
            // Dans le contexte de Commande, une exception ici devrait être gérée par la transaction.
        }
        return produit;
    }
}
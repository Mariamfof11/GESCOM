// src/main/java/ism/mae/repository/impl/CategorieRepositoryImpl.java
package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.Categorie;
import ism.mae.repository.CategorieRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieRepositoryImpl implements CategorieRepository {

    // Helper pour mapper le ResultSet en objet Categorie
    private Categorie mapResultSetToCategorie(ResultSet rs) throws SQLException {
        return Categorie.builder()
                .id(rs.getInt("id"))
                .name(rs.getString("name"))
                .build();
    }

    // NOUVELLE MÉTHODE : Insertion d'une catégorie
    @Override
    public Categorie insert(Categorie categorie) {
        final String SQL_INSERT = "INSERT INTO categories (name) VALUES (?)";
        try (Connection conn = Database.getConnection(); // Utilisation de Database.java (Étape 1)
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, categorie.getName());
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    categorie.setId(rs.getInt(1)); // Récupérer l'ID généré
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categorie;
    }

    // MÉTHODE EXISTANTE : Trouver toutes les catégories
    @Override
    public List<Categorie> findAll() {
        List<Categorie> categories = new ArrayList<>();
        final String SQL_SELECT_ALL = "SELECT id, name FROM categories";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                categories.add(mapResultSetToCategorie(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    // MÉTHODE EXISTANTE : Trouver une catégorie par ID
    @Override
    public Optional<Categorie> findById(int id) {
        final String SQL_SELECT_ID = "SELECT id, name FROM categories WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ID)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCategorie(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
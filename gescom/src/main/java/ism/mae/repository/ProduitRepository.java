// src/main/java/ism/mae/repository/ProduitRepository.java
package ism.mae.repository;

import ism.mae.entity.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitRepository {
    Produit insertProduit(Produit produit);
    List<Produit> findAllProduits();
    List<Produit> findProduitsByCategorieId(int categorieId);
    Optional<Produit> findById(int id);
    // Méthode critique pour la transaction de commande
    Produit updateStock(Produit produit); 
}
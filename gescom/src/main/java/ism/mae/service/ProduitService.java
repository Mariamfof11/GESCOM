// src/main/java/ism/mae/service/ProduitService.java
package ism.mae.service;

import ism.mae.entity.Produit;
import java.util.List;
import java.util.Optional; // Ajout nécessaire pour la méthode findById dans CommandeServiceImpl

public interface ProduitService {
    
    // NOUVELLE MÉTHODE REQUISE PAR RSVIEW
    Produit addProduit(Produit produit); 
    
    List<Produit> getAllProduits();
    List<Produit> getProduitsByCategorie(int categorieId);
    
    // Ajout de cette méthode si elle n'est pas déjà dans votre version
    Optional<Produit> getProduitById(int id);
}

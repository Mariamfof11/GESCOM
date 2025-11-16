// src/main/java/ism/mae/service/impl/ProduitServiceImpl.java
package ism.mae.service.impl;

import ism.mae.entity.Produit;
import ism.mae.repository.ProduitRepository;
import ism.mae.service.ProduitService;

import java.util.List;
import java.util.Optional; // Import pour Optional

public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;

    public ProduitServiceImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    // NOUVELLE IMPLÉMENTATION
    @Override
    public Produit addProduit(Produit produit) {
        return produitRepository.insertProduit(produit);
    }
    
    // ... (Les autres méthodes findAll, findByCategorieId, etc.)

    @Override
    public List<Produit> getAllProduits() {
        return produitRepository.findAllProduits();
    }

    @Override
    public List<Produit> getProduitsByCategorie(int categorieId) {
        return produitRepository.findProduitsByCategorieId(categorieId);
    }

    // IMPLÉMENTATION AJOUTÉE (si manquante)
    @Override
    public Optional<Produit> getProduitById(int id) {
        return produitRepository.findById(id);
    }
}

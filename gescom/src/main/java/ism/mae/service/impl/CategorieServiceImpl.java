// src/main/java/ism/mae/service/impl/CategorieServiceImpl.java
package ism.mae.service.impl;

import ism.mae.entity.Categorie;
import ism.mae.repository.CategorieRepository; // Utilise le Repository
import ism.mae.service.CategorieService;

import java.util.List;
import java.util.Optional;

public class CategorieServiceImpl implements CategorieService {

    private final CategorieRepository categorieRepository;

    public CategorieServiceImpl(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    @Override
    public Categorie addCategorie(Categorie categorie) {
        // Logique métier minimale, délègue la persistance au Repository
        return categorieRepository.insert(categorie);
    }

    @Override
    public List<Categorie> getAllCategories() {
        return categorieRepository.findAll();
    }

    @Override
    public Optional<Categorie> getCategorieById(int id) {
        return categorieRepository.findById(id);
    }
}
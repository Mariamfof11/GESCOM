// src/main/java/ism/mae/service/CategorieService.java
package ism.mae.service;

import ism.mae.entity.Categorie;
import java.util.List;
import java.util.Optional;

public interface CategorieService {
    Categorie addCategorie(Categorie categorie);
    List<Categorie> getAllCategories();
    Optional<Categorie> getCategorieById(int id);
}
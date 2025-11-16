// src/main/java/ism/mae/repository/CategorieRepository.java
package ism.mae.repository;

import ism.mae.entity.Categorie;
import java.util.List;
import java.util.Optional;

public interface CategorieRepository {
    Categorie insert(Categorie categorie);
    List<Categorie> findAll();
    Optional<Categorie> findById(int id);
}

// src/main/java/ism/mae/repository/CommandeRepository.java
package ism.mae.repository;

import ism.mae.entity.Commande;
import java.util.List;
import java.util.Optional;

public interface CommandeRepository {
    // CRITIQUE : Cette méthode DOIT être transactionnelle dans l'implémentation.
    Commande insertCommande(Commande commande); 
    List<Commande> findAllCommandes();
    Optional<Commande> findById(int commandeId);
}
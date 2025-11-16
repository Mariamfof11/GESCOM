// src/main/java/ism/mae/service/CommandeService.java
package ism.mae.service;

import ism.mae.entity.Commande;
import java.util.List;

public interface CommandeService {
    // La méthode principale qui inclut la logique métier (vérification de stock)
    Commande passerCommande(Commande commande); 
    List<Commande> getAllCommandes();
    Commande getCommandeById(int id);
}
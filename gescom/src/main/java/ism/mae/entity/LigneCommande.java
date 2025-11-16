// src/main/java/ism/mae/entity/LigneCommande.java
package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LigneCommande {
    private int id;
    private double quantite;
    // Prix unitaire au moment de la vente (important pour l'historique)
    private double prixUnitaire; 

    // Relation N:1 vers Commande (pour l'hydratation si besoin, mais pas nécessaire pour l'insertion)
    private Commande commande; 

    // Relation N:1 vers Produit (pour identifier le produit vendu et son détail)
    private Produit produit; 
}
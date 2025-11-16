// src/main/java/ism/mae/entity/Produit.java
package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Produit {
    private int id;
    private String name;
    private double qteStock;
    private double pu; // Prix Unitaire

    // Relation N:1 vers Categorie (pour l'affichage et le filtrage)
    private Categorie categorie;
}
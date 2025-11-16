// src/main/java/ism/mae/entity/Commande.java
package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Builder.Default;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
public class Commande {
    private int id;
    private LocalDate dateCommande;
    private double montantTotal;

    // Relation 1:N vers LigneCommande
    @Default
    private List<LigneCommande> lignes = new ArrayList<>();
}
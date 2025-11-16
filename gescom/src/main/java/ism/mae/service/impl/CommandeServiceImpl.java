// src/main/java/ism/mae/service/impl/CommandeServiceImpl.java
package ism.mae.service.impl;

import ism.mae.entity.Commande;
import ism.mae.entity.LigneCommande;
import ism.mae.entity.Produit;
import ism.mae.repository.CommandeRepository;
import ism.mae.repository.ProduitRepository; // Assurez-vous que cet import est présent
import ism.mae.service.CommandeService;

import java.util.List;
import java.util.Optional;

public class CommandeServiceImpl implements CommandeService {

    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository; // 👈 Correction ici (ProduitRepository)

    // Injection des deux Repositories nécessaires (DIP)
    // NOTE : L'erreur était une faute de frappe dans 'ProduuitRepository' que j'ai corrigée en 'ProduitRepository'
    public CommandeServiceImpl(CommandeRepository commandeRepository, ProduitRepository produitRepository) {
        this.commandeRepository = commandeRepository;
        this.produitRepository = produitRepository;
    }

    @Override
    public Commande passerCommande(Commande commande) {
        double montantTotal = 0;

        // 1. Logique métier : Vérification et hydratation du stock
        for (LigneCommande ligne : commande.getLignes()) {
            Optional<Produit> optionalProduit = produitRepository.findById(ligne.getProduit().getId());
            
            if (!optionalProduit.isPresent()) {
                System.err.println("Erreur: Produit avec ID " + ligne.getProduit().getId() + " non trouvé.");
                return null; 
            }
            
            Produit produitEnStock = optionalProduit.get();
            
            // Vérification de stock (CRITIQUE)
            if (produitEnStock.getQteStock() < ligne.getQuantite()) {
                System.err.println("Erreur: Stock insuffisant pour le produit " + produitEnStock.getName());
                return null; 
            }
            
            // Calcul du prix et hydratation
            double prixUnitaireVente = produitEnStock.getPu();
            double sousTotal = ligne.getQuantite() * prixUnitaireVente;
            
            // Mise à jour de la ligne de commande avec les données vérifiées
            ligne.setPrixUnitaire(prixUnitaireVente);
            ligne.setProduit(produitEnStock); // Hydrater la ligne avec le produit complet
            montantTotal += sousTotal;
        }

        // 2. Préparation finale de la Commande
        commande.setMontantTotal(montantTotal);

        // 3. Appel de la Transaction BDD
        return commandeRepository.insertCommande(commande);
    }

    @Override
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAllCommandes();
    }

    @Override
    public Commande getCommandeById(int id) {
        return commandeRepository.findById(id).orElse(null);
    }
}
// src/main/java/ism/mae/views/BoutiquierView.java
package ism.mae.views;

import ism.mae.entity.Commande;
import ism.mae.entity.LigneCommande;
import ism.mae.entity.Produit;
import ism.mae.service.CommandeService;
import ism.mae.service.ProduitService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BoutiquierView {

    private final CommandeService commandeService;
    private final ProduitService produitService;
    private final Scanner scanner = new Scanner(System.in);

    // Injection des services
    public BoutiquierView(CommandeService commandeService, ProduitService produitService) {
        this.commandeService = commandeService;
        this.produitService = produitService;
    }

    public void menu() {
        System.out.println("\n--- Espace Boutiquier ---");
        System.out.println("1- Enregistrer une commande");
        System.out.println("2- Lister les commandes");
        System.out.println("3- Voir les Détails d'une Commande");
        System.out.println("4- Quitter");
    }

    public void main() {
        int choix;
        do {
            menu();
            System.out.print("Entrez votre choix : ");
            choix = scanner.nextInt();
            scanner.nextLine(); 

            switch (choix) {
                case 1:
                    enregistrerCommande();
                    break;
                case 2:
                    listerCommandes();
                    break;
                case 3:
                    voirDetailsCommande();
                    break;
                case 4:
                    System.out.println("Déconnexion de l'espace Boutiquier.");
                    break;
                default:
                    System.out.println("Choix invalide. Réessayez.");
            }
        } while (choix != 4);
    }
    
    private void enregistrerCommande() {
        Commande commande = Commande.builder()
                                    .dateCommande(LocalDate.now())
                                    .lignes(new ArrayList<>())
                                    .build();
        String reponse;

        System.out.println("\n--- Enregistrement d'une Nouvelle Commande ---");
        
        do {
            // 1. Afficher les produits disponibles (Réutilise la logique de RsView)
            List<Produit> produits = produitService.getAllProduits();
            if (produits.isEmpty()) {
                System.out.println("Aucun produit en stock. Impossible de passer commande.");
                return;
            }
            displayProduits(produits, "Produits Disponibles (Stock actuel)");
            
            // 2. Saisie du produit et de la quantité
            System.out.print("Entrez l'ID du produit à ajouter : ");
            int prodId = scanner.nextInt();
            System.out.print("Entrez la quantité désirée : ");
            double qte = scanner.nextDouble();
            scanner.nextLine();
            
            // Crée une ligne de commande temporaire avec ID produit et quantité
            LigneCommande ligne = LigneCommande.builder()
                                               .quantite(qte)
                                               // On ne renseigne pas le prix ici, le Service le fera avec le PU en BDD
                                               .produit(Produit.builder().id(prodId).build()) 
                                               .build();
            commande.getLignes().add(ligne);
            
            System.out.print("Ajouter un autre produit au panier ? (o/n) : ");
            reponse = scanner.nextLine().trim().toLowerCase();
        } while (reponse.equals("o"));

        if (commande.getLignes().isEmpty()) {
            System.out.println("Commande annulée car le panier est vide.");
            return;
        }

        // 3. Appel du service pour valider le stock et enregistrer la transaction
        Commande commandeFinalisee = commandeService.passerCommande(commande);

        if (commandeFinalisee != null) {
            System.out.println("\n✅ Commande N°" + commandeFinalisee.getId() + " enregistrée avec succès !");
            System.out.println("Montant Total: " + commandeFinalisee.getMontantTotal() + " FCFA.");
        } else {
            System.out.println("\n❌ Échec de l'enregistrement de la commande (Stock insuffisant ou produit non valide).");
        }
    }
    
    private void listerCommandes() {
        List<Commande> commandes = commandeService.getAllCommandes();
        if (commandes.isEmpty()) {
            System.out.println("Aucune commande enregistrée.");
            return;
        }
        System.out.println("\n--- Liste des Commandes ---");
        System.out.printf("%-5s | %-15s | %s%n", "ID", "DATE", "MONTANT TOTAL");
        System.out.println("--------------------------------");
        for (Commande cmd : commandes) {
            System.out.printf("%-5d | %-15s | %.2f FCFA%n", 
                                cmd.getId(), cmd.getDateCommande().toString(), cmd.getMontantTotal());
        }
    }
    
    private void voirDetailsCommande() {
        listerCommandes();
        System.out.print("Entrez l'ID de la commande à détailler : ");
        int cmdId = scanner.nextInt();
        scanner.nextLine();

        Commande commande = commandeService.getCommandeById(cmdId);

        if (commande == null) {
            System.out.println("Commande non trouvée.");
            return;
        }

        System.out.println("\n--- Détails Commande N°" + commande.getId() + " ---");
        System.out.println("Date: " + commande.getDateCommande());
        System.out.println("Montant Total: " + String.format("%.2f FCFA", commande.getMontantTotal()));
        System.out.println("Lignes de Commande:");
        
        System.out.printf("%-5s | %-30s | %-10s | %s%n", "ID", "PRODUIT", "P.U. VENTE", "QUANTITÉ");
        System.out.println("-------------------------------------------------------------------");
        
        // Note : Le produit dans la LigneCommande a été hydraté par le Service au minimum (ID + P.U. actuel)
        // Pour afficher le NOM, il faudrait une étape d'hydratation complète ici ou dans le Service.
        // On affiche le Nom du Produit si le service l'a hydraté.
        for (LigneCommande ligne : commande.getLignes()) {
            String prodName = ligne.getProduit() != null ? ligne.getProduit().getName() : "ID: " + ligne.getProduit().getId();
            System.out.printf("%-5d | %-30s | %-10.2f | %.2f%n", 
                                ligne.getId(), prodName, ligne.getPrixUnitaire(), ligne.getQuantite());
        }
    }
    
    // Fonction d'aide pour l'affichage des produits
    private void displayProduits(List<Produit> produits, String titre) {
        System.out.println("\n--- " + titre + " ---");
        System.out.printf("%-5s | %-30s | %-10s | %s%n", "ID", "NOM", "PRIX UNITAIRE", "STOCK");
        System.out.println("---------------------------------------------------------");
        for (Produit prod : produits) {
            System.out.printf("%-5d | %-30s | %-13.2f | %.2f%n", 
                                prod.getId(), prod.getName(), prod.getPu(), prod.getQteStock());
        }
    }
}

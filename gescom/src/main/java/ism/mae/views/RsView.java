// src/main/java/ism/mae/views/RsView.java
package ism.mae.views;

import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.service.CategorieService;
import ism.mae.service.ProduitService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class RsView {

    private final CategorieService categorieService;
    private final ProduitService produitService;
    private final Scanner scanner = new Scanner(System.in);

    // Injection des services via le constructeur
    public RsView(CategorieService categorieService, ProduitService produitService) {
        this.categorieService = categorieService;
        this.produitService = produitService;
    }

    public void menu() {
        System.out.println("\n--- Espace Responsable Stock ---");
        System.out.println("1- Ajouter Catégorie de Produit");
        System.out.println("2- Lister les catégories");
        System.out.println("3- Ajouter un Produit");
        System.out.println("4- Lister les Produits");
        System.out.println("5- Filtrer les Produits par Catégorie");
        System.out.println("6- Quitter");
    }

    public void main() {
        int choix;
        do {
            menu();
            System.out.print("Entrez votre choix : ");
            choix = scanner.nextInt();
            scanner.nextLine(); // Consomme la nouvelle ligne

            switch (choix) {
                case 1:
                    addCategorie();
                    break;
                case 2:
                    listCategories();
                    break;
                case 3:
                    addProduit();
                    break;
                case 4:
                    listProduits();
                    break;
                case 5:
                    filterProduitsByCategorie();
                    break;
                case 6:
                    System.out.println("Déconnexion de l'espace Responsable Stock.");
                    break;
                default:
                    System.out.println("Choix invalide. Réessayez.");
            }
        } while (choix != 6);
    }

    private void addCategorie() {
        System.out.print("Nom de la nouvelle catégorie : ");
        String name = scanner.nextLine();
        Categorie newCat = Categorie.builder().name(name).build();
        categorieService.addCategorie(newCat);
        System.out.println("Catégorie ajoutée avec l'ID: " + newCat.getId());
    }

    private void listCategories() {
        List<Categorie> categories = categorieService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie enregistrée.");
            return;
        }
        System.out.println("\n--- Liste des Catégories ---");
        System.out.printf("%-5s | %s%n", "ID", "NOM");
        System.out.println("-------------------------");
        for (Categorie cat : categories) {
            System.out.printf("%-5d | %s%n", cat.getId(), cat.getName());
        }
    }
    
    private void addProduit() {
        // Afficher les catégories disponibles pour que l'utilisateur choisisse
        listCategories();
        if (categorieService.getAllCategories().isEmpty()) {
            System.out.println("Impossible d'ajouter un produit : créez d'abord une catégorie.");
            return;
        }

        System.out.print("ID de la catégorie parente : ");
        int catId = scanner.nextInt();
        scanner.nextLine();
        
        Optional<Categorie> optionalCat = categorieService.getCategorieById(catId);

        if (!optionalCat.isPresent()) {
            System.out.println("Catégorie non trouvée. Opération annulée.");
            return;
        }
        
        System.out.print("Nom du produit : ");
        String name = scanner.nextLine();
        
        System.out.print("Quantité en stock : ");
        double qteStock = scanner.nextDouble();
        
        System.out.print("Prix unitaire : ");
        double pu = scanner.nextDouble();
        scanner.nextLine();

        Produit newProd = Produit.builder()
                            .name(name)
                            .qteStock(qteStock)
                            .pu(pu)
                            .categorie(optionalCat.get())
                            .build();

        produitService.addProduit(newProd);
        System.out.println("Produit ajouté avec l'ID: " + newProd.getId());
    }

    private void listProduits() {
        List<Produit> produits = produitService.getAllProduits();
        displayProduits(produits, "Liste Complète des Produits");
    }

    private void filterProduitsByCategorie() {
        listCategories();
        System.out.print("Entrez l'ID de la catégorie à filtrer : ");
        int catId = scanner.nextInt();
        scanner.nextLine();
        
        List<Produit> produits = produitService.getProduitsByCategorie(catId);
        displayProduits(produits, "Produits filtrés par Catégorie ID " + catId);
    }
    
    private void displayProduits(List<Produit> produits, String titre) {
        if (produits.isEmpty()) {
            System.out.println("Aucun produit trouvé.");
            return;
        }
        System.out.println("\n--- " + titre + " ---");
        System.out.printf("%-5s | %-30s | %-10s | %-10s | %s%n", "ID", "NOM", "STOCK", "P.U.", "CATÉGORIE");
        System.out.println("-------------------------------------------------------------------");
        for (Produit prod : produits) {
            String catName = prod.getCategorie() != null ? prod.getCategorie().getName() : "N/A";
            System.out.printf("%-5d | %-30s | %-10.2f | %-10.2f | %s%n", 
                                prod.getId(), prod.getName(), prod.getQteStock(), prod.getPu(), catName);
        }
    }
}

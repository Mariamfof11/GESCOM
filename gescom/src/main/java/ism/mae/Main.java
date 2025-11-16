// src/main/java/ism/mae/Main.java
package ism.mae;

import ism.mae.entity.Role;
import ism.mae.entity.User;
import ism.mae.repository.CategorieRepository;
import ism.mae.repository.CommandeRepository;
import ism.mae.repository.ProduitRepository;
import ism.mae.repository.UserRepository;
import ism.mae.repository.impl.CategorieRepositoryImpl;
import ism.mae.repository.impl.CommandeRepositoryImpl;
import ism.mae.repository.impl.ProduitRepositoryImpl;
import ism.mae.repository.impl.UserRepositoryImpl; 
import ism.mae.service.CategorieService;
import ism.mae.service.CommandeService;
import ism.mae.service.ProduitService;
import ism.mae.service.UserService;
import ism.mae.service.impl.CategorieServiceImpl;
import ism.mae.service.impl.CommandeServiceImpl;
import ism.mae.service.impl.ProduitServiceImpl;
import ism.mae.service.impl.UserServiceImpl;
import ism.mae.views.BoutiquierView;
import ism.mae.views.RsView;

import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        
        // =======================================================
        // 1. Démarrage de l'application et Initialisation des Couches
        // =======================================================

        // 1.1. Initialisation des Repositories (Couche DAO)
        CategorieRepository categorieRepository = new CategorieRepositoryImpl();
        UserRepository userRepository = new UserRepositoryImpl();
        ProduitRepository produitRepository = new ProduitRepositoryImpl();
        CommandeRepository commandeRepository = new CommandeRepositoryImpl();

        // 1.2. Initialisation des Services (Couche Métier - Injection de Dépendances Manuelle)
        UserService userService = new UserServiceImpl(userRepository);
        CategorieService categorieService = new CategorieServiceImpl(categorieRepository);
        ProduitService produitService = new ProduitServiceImpl(produitRepository);
        // Le CommandeService a besoin du CommandeRepository ET du ProduitRepository
        CommandeService commandeService = new CommandeServiceImpl(commandeRepository, produitRepository); 

        // 1.3. Initialisation des Vues (Couche Présentation - Injection des Services)
        RsView rsView = new RsView(categorieService, produitService);
        BoutiquierView boutiquierView = new BoutiquierView(commandeService, produitService);

        // =======================================================
        // 2. Boucle de Connexion
        // =======================================================
        
        boolean running = true;
        while (running) {
            System.out.println("\n--- Application de Gestion de Stock et Commandes ---");
            System.out.println("Veuillez vous connecter.");
            
            System.out.print("Login: ");
            String login = scanner.nextLine();
            
            System.out.print("Mot de passe: ");
            String password = scanner.nextLine();

            Optional<User> optionalUser = userService.seConnecter(login, password);

            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                System.out.println("\nBienvenue, " + user.getName() + " !");
                
                // Redirection selon le rôle
                if (user.getRole() == Role.RESPONSABLE_STOCK) {
                    rsView.main(); // Lance le menu du Responsable Stock
                } else if (user.getRole() == Role.BOUTIQUIER) {
                    boutiquierView.main(); // Lance le menu du Boutiquier
                }
                
            } else {
                System.out.println("Identifiants incorrects. Veuillez réessayer.");
            }
            
            // Proposer de quitter l'application principale
            System.out.print("Voulez-vous quitter l'application principale ? (o/n) : ");
            String reponse = scanner.nextLine().trim().toLowerCase();
            if (reponse.equals("o")) {
                running = false;
            }
        }

        System.out.println("Fermeture de l'application. Au revoir !");
    }
}

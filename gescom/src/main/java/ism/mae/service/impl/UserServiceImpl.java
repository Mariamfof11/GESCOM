// src/main/java/ism/mae/service/impl/UserServiceImpl.java
package ism.mae.service.impl;

import ism.mae.entity.User;
import ism.mae.repository.UserRepository;
import ism.mae.service.UserService;

import java.util.Optional;

// Injection manuelle des dépendances via le constructeur
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> seConnecter(String login, String password) {
        Optional<User> optionalUser = userRepository.findByLogin(login);
        
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            // Dans une vraie application, utiliser un hash (comme BCrypt) pour le mot de passe
            if (user.getPassword().equals(password)) { 
                return Optional.of(user);
            }
        }
        return Optional.empty(); // Utilisateur non trouvé ou mot de passe incorrect
    }
}

// src/main/java/ism/mae/repository/UserRepository.java
package ism.mae.repository;

import ism.mae.entity.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByLogin(String login);
    // Ajoutez ici d'autres méthodes si votre application le nécessite, comme insert, etc.
}
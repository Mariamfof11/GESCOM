// src/main/java/ism/mae/service/UserService.java
package ism.mae.service;

import ism.mae.entity.User;
import java.util.Optional;

public interface UserService {
    Optional<User> seConnecter(String login, String password);
}

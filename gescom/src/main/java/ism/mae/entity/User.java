// src/main/java/ism/mae/entity/User.java
package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class User {
    private int id;
    private String name;
    private String login;
    private String password;
    private Role role; // Utilise l'énumération créée
}
// src/main/java/ism/mae/entity/Categorie.java
package ism.mae.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Categorie {
    private int id;
    private String name;
}
// src/main/java/ism/mae/repository/impl/UserRepositoryImpl.java
package ism.mae.repository.impl; // 👈 Le package .impl est correct ici

import ism.mae.config.Database;
import ism.mae.entity.Role;
import ism.mae.entity.User;
import ism.mae.repository.UserRepository; // 👈 Importe l'interface

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository { // 👈 Doit être une CLASSE et IMPLEMENTER l'interface

    @Override
    public Optional<User> findByLogin(String login) {
        final String SQL_FIND = "SELECT id, name, login, password, role FROM users WHERE login = ?";

        try (Connection conn = Database.getConnection(); // Utilisation du SRP
                PreparedStatement ps = conn.prepareStatement(SQL_FIND)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = User.builder()
                            .id(rs.getInt("id"))
                            .name(rs.getString("name"))
                            .login(rs.getString("login"))
                            .password(rs.getString("password"))
                            .role(Role.valueOf(rs.getString("role")))
                            .build();
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
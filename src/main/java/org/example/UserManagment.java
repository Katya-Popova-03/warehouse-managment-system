package org.example;

import java.sql.*;

public class UserManagment {

    // Метод за логин на потребителя
    public static boolean loginUser(String username, String password) {
        String query = "SELECT * FROM Users WHERE username = ? AND password = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, username);
            statement.setString(2, password); // Задължително използвай криптиране на паролата!

            ResultSet resultSet = statement.executeQuery();
            return resultSet.next(); // Ако има съвпадение, връща true
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Метод за вземане на роля на потребителя
    public static String getUserRole(String username) {
        String role = null;
        String query = "SELECT role FROM Users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                role = resultSet.getString("role");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return role;
    }
}



package org.example;

import java.sql.*;
import java.util.Scanner;

public class ClientManagment {

    // Метод за регистриране на клиента с транзакции
    public static void registerClient() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждане на име на клиента
        System.out.print("Въведете името на клиента: ");
        String clientName = scanner.nextLine();

        // Използваме вашия клас за връзка към базата данни
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Деактивираме автокомита за контролиране на транзакцията
            connection.setAutoCommit(false);

            String query = "INSERT INTO Client (Name) VALUES (?)";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, clientName);
                int rowsAffected = statement.executeUpdate();

                // Проверка дали е успешно добавен клиента
                if (rowsAffected > 0) {
                    // Потвърдете транзакцията, ако всичко е успешно
                    connection.commit();
                    System.out.println("Клиентът беше успешно регистриран!");
                } else {
                    // Ако не е добавен клиентът, извършваме откат
                    connection.rollback();
                    System.out.println("Грешка при регистрацията на клиента.");
                }
            } catch (SQLException e) {
                // Ако има грешка, откатваме всички промени
                connection.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Метод за изтриване на клиент с транзакции
    public static void deleteClient() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Въведете ID на клиента, който искате да изтриете: ");
        int clientId = scanner.nextInt();
        scanner.nextLine(); // Изчистване на буфера

        String query = "DELETE FROM Client WHERE ID = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Деактивираме автокомита за контролиране на транзакцията
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setInt(1, clientId);
                int rowsAffected = statement.executeUpdate();

                if (rowsAffected > 0) {
                    // Потвърдете транзакцията, ако всичко е успешно
                    connection.commit();
                    System.out.println("Клиентът беше успешно изтрит!");
                } else {
                    // Ако няма такъв клиент, извършваме откат
                    connection.rollback();
                    System.out.println("Грешка! Няма клиент с такова ID.");
                }
            } catch (SQLException e) {
                // Ако има грешка, откатваме всички промени
                connection.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

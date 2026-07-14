package org.example;

import java.sql.*;
import java.util.Scanner;

public class ShopManagment {

    // Метод за регистриране на нов магазин
    public static void registerShop() {
        Scanner scanner = new Scanner(System.in);
        // Въвеждаме име и адрес на магазина
        System.out.print("Въведете името на магазина: ");
        String shopName = scanner.nextLine();
        System.out.print("Въведете адреса на магазина: ");
        String shopAddress = scanner.nextLine();

        // SQL заявка за добавяне на нов магазин
        String query = "INSERT INTO Shop (Name, Address) VALUES (?, ?)";

        // Използваме вашия клас за свързване с базата данни
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false);  // Изключваме автоматичния комит на транзакции

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                // Поставяме стойностите за новия магазин
                statement.setString(1, shopName);
                statement.setString(2, shopAddress);

                // Изпълняваме заявката
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    // Потвърдете транзакцията, ако всичко е успешно
                    connection.commit();
                    System.out.println("Магазинът беше успешно регистриран!");
                } else {
                    System.out.println("Грешка при регистрацията на магазина.");
                }
            } catch (SQLException e) {
                // В случай на грешка, връщаме всички промени
                connection.rollback();
                System.err.println("Грешка при регистрацията на магазина: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.err.println("Грешка при свързването с базата данни: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод за изтриване на магазин
    public static void deleteShop() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Въведете ID на магазина, който искате да изтриете: ");
        int shopId = scanner.nextInt();
        scanner.nextLine(); // Почистване на буфера

        // Проверяваме дали магазинът има свързани записи в таблицата sale
        String checkQuery = "SELECT COUNT(*) FROM sale WHERE IDShop = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false); // Изключваме автокомита

            try (PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {
                checkStatement.setInt(1, shopId);
                ResultSet resultSet = checkStatement.executeQuery();
                resultSet.next();

                // Ако има свързани записи, не можем да изтрием магазина
                if (resultSet.getInt(1) > 0) {
                    System.out.println("Не можете да изтриете магазина, тъй като има свързани записи в таблицата sale.");
                    connection.rollback();  // Отменяме транзакцията
                    return;
                }

                // Ако няма свързани записи, продължаваме с изтриването на магазина
                String deleteQuery = "DELETE FROM Shop WHERE ID = ?";
                try (PreparedStatement deleteStatement = connection.prepareStatement(deleteQuery)) {
                    deleteStatement.setInt(1, shopId);
                    int rowsAffected = deleteStatement.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Магазинът беше успешно изтрит!");
                        connection.commit();  // Потвърждаваме транзакцията
                    } else {
                        System.out.println("Грешка! Няма магазин с такова ID.");
                    }
                }

            } catch (SQLException e) {
                // В случай на грешка, връщаме всички промени
                connection.rollback();
                System.err.println("Грешка при изтриването на магазина: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.err.println("Грешка при свързването с базата данни: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

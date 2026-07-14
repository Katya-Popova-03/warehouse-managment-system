package org.example;

import java.sql.*;
import java.util.Scanner;

public class DistributorManagment {

    // Метод за регистриране на нов дистрибутор
    public static void registerNewDistributor() {
        Scanner scanner = new Scanner(System.in);
        // Въвеждаме информацията за новия дистрибутор
        System.out.print("Въведете име на дистрибутор: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Името на дистрибутор не може да бъде празно.");
            return;
        }

        System.out.print("Въведете Bullstat на дистрибутор: ");
        String bullstat = scanner.nextLine().trim();

        if (bullstat.isEmpty()) {
            System.out.println("Bullstat не може да бъде празен.");
            return;
        }

        // Валидация за Bullstat (примерен формат: 123456789)
        if (!bullstat.matches("\\d{9}")) {
            System.out.println("Bullstat трябва да съдържа точно 9 цифри.");
            return;
        }

        System.out.print("Въведете седалище на дистрибутор: ");
        String headquarters = scanner.nextLine().trim();

        if (headquarters.isEmpty()) {
            System.out.println("Седалището на дистрибутор не може да бъде празно.");
            return;
        }

        // SQL заявка за добавяне на нов дистрибутор
        String query = "INSERT INTO Distributor (Name, Bullstat, Headquarters) VALUES (?, ?, ?)";

        // Използваме вашия клас за свързване с базата данни
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            // Поставяне на стойностите за новия дистрибутор
            statement.setString(1, name);
            statement.setString(2, bullstat);
            statement.setString(3, headquarters);

            // Изпълняваме заявката
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Дистрибуторът беше успешно регистриран!");
            } else {
                System.out.println("Грешка при регистрирането на дистрибутор.");
            }

        } catch (SQLException e) {
            System.err.println("Грешка при свързването с базата данни: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод за изтриване на дистрибутор с транзакции
    public static void deleteDistributor() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Въведете ID на дистрибутора, който искате да изтриете: ");
        int distributorId = scanner.nextInt();
        scanner.nextLine(); // Изчистване на буфера

        // Стъпка 1: Извършваме всички операции в рамките на една транзакция
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false);

            // Проверка за свързани записи в product_delivery
            String checkProductDeliveryQuery = "SELECT COUNT(*) FROM product_delivery WHERE IDDelivery IN (SELECT ID FROM delivery WHERE IDDistributor = ?)";
            try (PreparedStatement checkProductDeliveryStatement = connection.prepareStatement(checkProductDeliveryQuery)) {
                checkProductDeliveryStatement.setInt(1, distributorId);
                ResultSet rs = checkProductDeliveryStatement.executeQuery();
                rs.next();
                int countProductDeliveries = rs.getInt(1);

                if (countProductDeliveries > 0) {
                    System.out.println("Намерени са свързани записи в product_delivery. Те ще бъдат изтрити.");
                }

                // Стъпка 2: Първо изтриваме свързаните записи в таблицата product_delivery
                String deleteProductDeliveryQuery = "DELETE FROM product_delivery WHERE IDDelivery IN (SELECT ID FROM delivery WHERE IDDistributor = ?)";
                try (PreparedStatement deleteProductDeliveryStatement = connection.prepareStatement(deleteProductDeliveryQuery)) {
                    deleteProductDeliveryStatement.setInt(1, distributorId);
                    int rowsAffected = deleteProductDeliveryStatement.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Свързаните записи в таблицата product_delivery бяха изтрити.");
                    } else {
                        System.out.println("Няма свързани записи в таблицата product_delivery.");
                    }
                }

                // Стъпка 3: Премахваме свързаните записи в таблицата delivery
                String deleteDeliveryQuery = "DELETE FROM delivery WHERE IDDistributor = ?";
                try (PreparedStatement deleteDeliveryStatement = connection.prepareStatement(deleteDeliveryQuery)) {
                    deleteDeliveryStatement.setInt(1, distributorId);
                    int rowsAffected = deleteDeliveryStatement.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Свързаните записи в таблицата delivery бяха изтрити.");
                    } else {
                        System.out.println("Няма свързани записи в таблицата delivery.");
                    }
                }

                // Стъпка 4: Изтриване на самия дистрибутор
                String deleteDistributorQuery = "DELETE FROM Distributor WHERE ID = ?";
                try (PreparedStatement deleteDistributorStatement = connection.prepareStatement(deleteDistributorQuery)) {
                    deleteDistributorStatement.setInt(1, distributorId);
                    int rowsAffected = deleteDistributorStatement.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Дистрибуторът беше успешно изтрит!");
                        connection.commit(); // Потвърдете транзакцията
                    } else {
                        System.out.println("Грешка! Няма дистрибутор с такова ID.");
                        connection.rollback(); // Отменете транзакцията при неуспех
                    }
                }

            } catch (SQLException e) {
                // При грешка по време на транзакцията, правим откат
                connection.rollback();
                System.err.println("Грешка при изтриването на дистрибутор: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (SQLException e) {
            System.err.println("Грешка при свързването с базата данни: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

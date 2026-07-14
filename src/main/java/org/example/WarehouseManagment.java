package org.example;

import java.sql.*;
import java.util.Scanner;

public class WarehouseManagment {

    private Scanner scanner;

    public WarehouseManagment(Scanner scanner) {
        this.scanner = scanner;
    }

    // Метод за регистриране на нов склад
    public void registerWarehouse() {
        // Въвеждаме име и адрес на склада
        System.out.print("Въведете името на склада: ");
        String warehouseName = scanner.nextLine();
        System.out.print("Въведете адреса на склада: ");
        String warehouseAddress = scanner.nextLine();

        // SQL заявка за добавяне на нов склад
        String query = "INSERT INTO Warehouse (Name, Address) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            // Поставяме стойностите за новия склад
            statement.setString(1, warehouseName);
            statement.setString(2, warehouseAddress);

            // Изпълняваме заявката
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Складът беше успешно регистриран!");
            } else {
                System.out.println("Грешка при регистрацията на склада.");
            }

        } catch (SQLException e) {
            System.err.println("Грешка при свързването с базата данни: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод за изтриване на склад, като първо се изтриват свързаните записи
    public static void deleteWarehouse() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Въведете ID на склада, който искате да изтриете: ");
        int warehouseId = scanner.nextInt();
        scanner.nextLine(); // Почистване на буфера

        Connection connection = null;  // Декларираме connection извън try блока

        try {
            // Възстановяваме връзката с базата данни
            connection = DatabaseConnection.getConnection();

            // Стъпка 1: Изтриване на свързаните записи в таблицата charging_product (ако има такива)
            String deleteChargingProductQuery = "DELETE FROM charging_product WHERE IDCharging IN (SELECT ID FROM charging WHERE IDWarehouse = ?)";
            try (PreparedStatement deleteChargingProductStatement = connection.prepareStatement(deleteChargingProductQuery)) {

                deleteChargingProductStatement.setInt(1, warehouseId);
                int rowsAffected = deleteChargingProductStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Свързаните записи в таблицата charging_product бяха изтрити.");
                } else {
                    System.out.println("Няма свързани записи в таблицата charging_product.");
                }

                // Стъпка 2: Изтриване на свързаните записи в таблицата charging
                String deleteChargingQuery = "DELETE FROM charging WHERE IDWarehouse = ?";
                try (PreparedStatement deleteChargingStatement = connection.prepareStatement(deleteChargingQuery)) {

                    deleteChargingStatement.setInt(1, warehouseId);
                    rowsAffected = deleteChargingStatement.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Свързаните записи в таблицата charging бяха изтрити.");
                    } else {
                        System.out.println("Няма свързани записи в таблицата charging.");
                    }

                    // Стъпка 3: Изтриване на свързаните записи в таблицата payment
                    String deletePaymentQuery = "DELETE FROM payment WHERE IDDelivery IN (SELECT ID FROM delivery WHERE IDWarehouse = ?)";
                    try (PreparedStatement deletePaymentStatement = connection.prepareStatement(deletePaymentQuery)) {

                        deletePaymentStatement.setInt(1, warehouseId);
                        rowsAffected = deletePaymentStatement.executeUpdate();

                        if (rowsAffected > 0) {
                            System.out.println("Свързаните записи в таблицата payment бяха изтрити.");
                        } else {
                            System.out.println("Няма свързани записи в таблицата payment.");
                        }

                        // Стъпка 4: Изтриване на свързаните записи в таблицата product_delivery
                        String deleteProductDeliveryQuery = "DELETE FROM product_delivery WHERE IDDelivery IN (SELECT ID FROM delivery WHERE IDWarehouse = ?)";
                        try (PreparedStatement deleteProductDeliveryStatement = connection.prepareStatement(deleteProductDeliveryQuery)) {

                            deleteProductDeliveryStatement.setInt(1, warehouseId);
                            rowsAffected = deleteProductDeliveryStatement.executeUpdate();

                            if (rowsAffected > 0) {
                                System.out.println("Свързаните записи в таблицата product_delivery бяха изтрити.");
                            } else {
                                System.out.println("Няма свързани записи в таблицата product_delivery.");
                            }

                            // Стъпка 5: Изтриване на свързаните записи в таблицата delivery
                            String deleteDeliveryQuery = "DELETE FROM delivery WHERE IDWarehouse = ?";
                            try (PreparedStatement deleteDeliveryStatement = connection.prepareStatement(deleteDeliveryQuery)) {

                                deleteDeliveryStatement.setInt(1, warehouseId);
                                rowsAffected = deleteDeliveryStatement.executeUpdate();

                                if (rowsAffected > 0) {
                                    System.out.println("Свързаните записи в таблицата delivery бяха изтрити.");
                                } else {
                                    System.out.println("Няма свързани записи в таблицата delivery.");
                                }

                                // Стъпка 6: Изтриване на самия склад
                                String deleteWarehouseQuery = "DELETE FROM Warehouse WHERE ID = ?";
                                try (PreparedStatement deleteWarehouseStatement = connection.prepareStatement(deleteWarehouseQuery)) {
                                    deleteWarehouseStatement.setInt(1, warehouseId);
                                    rowsAffected = deleteWarehouseStatement.executeUpdate();

                                    if (rowsAffected > 0) {
                                        System.out.println("Складът беше успешно изтрит!");
                                    } else {
                                        System.out.println("Грешка! Няма склад с такова ID.");
                                    }
                                }

                            }

                        }

                    }

                }

            }

        } catch (SQLException e) {
            System.err.println("Грешка при изтриване на склад: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Затваряме връзката с базата данни
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Грешка при затваряне на връзката: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

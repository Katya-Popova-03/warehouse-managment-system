package org.example;

import java.sql.*;

public class InventoryReport {

    // Метод за изготвяне на справка за стокови наличности по магазини
    public static void generateStockReport() {
        String query = "SELECT Product.ID, Shop.Name, " +
                "SUM(Charging_Product.Quantity) - SUM(Sale_Product.Quantity) AS Quantity " +
                "FROM Product " +
                "INNER JOIN Charging_Product ON Product.ID = Charging_Product.IDProduct " +
                "INNER JOIN Sale_Product ON Product.ID = Sale_Product.IDProduct " +
                "LEFT OUTER JOIN Sale ON Sale.ID = Sale_Product.IDSale " +
                "LEFT OUTER JOIN Shop ON Shop.ID = Sale.IDShop " +
                "GROUP BY Product.ID, Shop.Name";  // Добавяме Product.ID и Shop.Name в GROUP BY

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("Справка: Стокови наличности по магазини");
            while (resultSet.next()) {
                int productId = resultSet.getInt("ID");
                String shopName = resultSet.getString("Name");
                int quantity = resultSet.getInt("Quantity");

                System.out.println("Продукт ID: " + productId + ", Магазин: " + shopName + ", Налично количество: " + quantity);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на справката.");
        }
    }

    // Метод за изготвяне на справка за стокови наличности по складове
    public static void generateStockReportByWarehouse() {
        String query = "SELECT Product.ID, Warehouse.Name, " +
                "SUM(Product_Delivery.Quantity) - COALESCE(SUM(Sale_Product.Quantity), 0) - COALESCE(SUM(Charging_Product.Quantity), 0) AS Quantity " +
                "FROM Product " +
                "INNER JOIN Product_Delivery ON Product.ID = Product_Delivery.IDProduct " +
                "INNER JOIN Delivery ON Delivery.ID = Product_Delivery.IDDelivery " +
                "INNER JOIN Warehouse ON Delivery.IDWarehouse = Warehouse.ID " +
                "LEFT OUTER JOIN Sale_Product ON Product.ID = Sale_Product.IDProduct " +
                "LEFT OUTER JOIN Sale ON Sale.ID = Sale_Product.IDSale " +
                "LEFT OUTER JOIN Charging_Product ON Product.ID = Charging_Product.IDProduct " +  // Добавяме Charging_Product
                "GROUP BY Product.ID, Warehouse.Name";  // Добавяме Product.ID и Warehouse.Name в GROUP BY

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("Справка: Стокови наличности по складове");
            while (resultSet.next()) {
                int productId = resultSet.getInt("ID");
                String warehouseName = resultSet.getString("Name");
                int quantity = resultSet.getInt("Quantity");

                System.out.println("Продукт ID: " + productId + ", Склад: " + warehouseName + ", Налично количество: " + quantity);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на справката.");
        }
    }

    // Метод за изготвяне на справка за стокови наличности по стоки
    public static void generateStockReportByProduct() {
        String query = "SELECT Product.ID, " +
                "COALESCE(SUM(Product_Delivery.Quantity), 0) - COALESCE(SUM(Sale_Product.Quantity), 0) AS Quantity " +
                "FROM Product " +
                "LEFT OUTER JOIN Sale_Product ON Product.ID = Sale_Product.IDProduct " +
                "LEFT OUTER JOIN Sale ON Sale.ID = Sale_Product.IDSale " +
                "LEFT OUTER JOIN Product_Delivery ON Product.ID = Product_Delivery.IDProduct " +
                "LEFT OUTER JOIN Delivery ON Delivery.ID = Product_Delivery.IDDelivery " +
                "GROUP BY Product.ID";  // Само Product.ID е в GROUP BY, тъй като няма други колони

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("Справка: Стокови наличности в бройки по стоки");
            while (resultSet.next()) {
                int productId = resultSet.getInt("ID");
                int quantity = resultSet.getInt("Quantity");

                System.out.println("Продукт ID: " + productId + ", Налично количество: " + quantity);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на справката.");
        }
    }
}

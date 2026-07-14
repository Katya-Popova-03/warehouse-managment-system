package org.example;

import java.sql.*;

public class UnpaidAmountReport {

    // Метод за изготвяне на справка за неиздължени суми по всички доставки
    public static void generateUnpaidAmountReport() {
        String query = "SELECT Delivery.ID, " +
                "SUM(CASE WHEN Payment.Type = 'm' THEN Payment.Value ELSE 0 END) AS Amount_due, " +
                "(SUM(Product_Delivery.Quantity) * Product.DeliveryPrice) - COALESCE(SUM(Payment.Value), 0) AS Remainder " +
                "FROM Delivery " +
                "INNER JOIN Product_Delivery ON Product_Delivery.IDDelivery = Delivery.ID " +
                "INNER JOIN Product ON Product.ID = Product_Delivery.IDProduct " +
                "LEFT OUTER JOIN Payment ON Payment.IDDelivery = Delivery.ID " +
                "GROUP BY Delivery.ID, Product.DeliveryPrice"; // Сума на Quantity и добавяне на DeliveryPrice в GROUP BY

        executeUnpaidAmountQuery(query, "Доставка");
    }

    // Метод за изготвяне на справка за неизплатени суми по всички продажби
    public static void generateUnpaidAmountSalesReport() {
        String query = "SELECT Sale.ID, " +
                "SUM(CASE WHEN Payment.Type = 'm' THEN Payment.Value ELSE 0 END) AS Amount_due, " +
                "(SUM(Sale_Product.Quantity) * Product.SalePrice) - COALESCE(SUM(Payment.Value), 0) AS Remainder " +
                "FROM Sale " +
                "INNER JOIN Sale_Product ON Sale_Product.IDSale = Sale.ID " +
                "INNER JOIN Product ON Product.ID = Sale_Product.IDProduct " +
                "LEFT OUTER JOIN Payment ON Payment.IDSale = Sale.ID " +
                "GROUP BY Sale.ID, Product.SalePrice"; // Сума на Quantity и добавяне на SalePrice в GROUP BY

        executeUnpaidAmountQuery(query, "Продажба");
    }

    public static double getUnpaidAmountByDeliveryId(int deliveryId) {
        String query = "SELECT " +
                "(SUM(Product_Delivery.Quantity * Product.DeliveryPrice) - COALESCE(SUM(Payment.Value), 0)) AS Remainder " +
                "FROM Delivery " +
                "INNER JOIN Product_Delivery ON Product_Delivery.IDDelivery = Delivery.ID " +
                "INNER JOIN Product ON Product.ID = Product_Delivery.IDProduct " +
                "LEFT OUTER JOIN Payment ON Payment.IDDelivery = Delivery.ID " +
                "WHERE Delivery.ID = ? " +
                "GROUP BY Delivery.ID"; // Това си остава непроменено

        return executeUnpaidAmountQuery(query, deliveryId);
    }

    public static double getUnpaidAmountBySaleId(int saleId) {
        String query = "SELECT " +
                "(SUM(Sale_Product.Quantity * Product.SalePrice) - COALESCE(SUM(Payment.Value), 0)) AS Remainder " +
                "FROM Sale " +
                "INNER JOIN Sale_Product ON Sale_Product.IDSale = Sale.ID " +
                "INNER JOIN Product ON Product.ID = Sale_Product.IDProduct " +
                "LEFT OUTER JOIN Payment ON Payment.IDSale = Sale.ID " +
                "WHERE Sale.ID = ? " +
                "GROUP BY Sale.ID, Product.SalePrice"; // Това също трябва да включва Product.SalePrice в GROUP BY

        return executeUnpaidAmountQuery(query, saleId);
    }

    private static double executeUnpaidAmountQuery(String query, int id) {
        double remainder = 0.0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    remainder = rs.getDouble("Remainder");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return remainder;
    }

    // Общ метод за изпълнение на справка
    private static void executeUnpaidAmountQuery(String query, String type) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("+-------------------+-------------------+-------------------+");
            System.out.printf("| %-17s | %-17s | %-17s |%n", type + " ID", "Платена сума", "Оставаща сума");
            System.out.println("+-------------------+-------------------+-------------------+");

            while (resultSet.next()) {
                int id = resultSet.getInt("ID");
                double amountDue = resultSet.getDouble("Amount_due");
                double remainder = resultSet.getDouble("Remainder");
                System.out.printf("| %-17d | %-17.2f | %-17.2f |%n", id, amountDue, remainder);
            }

            System.out.println("+-------------------+-------------------+-------------------+");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на справката.");
        }
    }

    // Общ метод за изпълнение на справка по ID
    private static void executeUnpaidAmountQueryById(String query, String type, int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                System.out.println("+-------------------+-------------------+-------------------+");
                System.out.printf("| %-17s | %-17s | %-17s |%n", type + " ID", "Платена сума", "Оставаща сума");
                System.out.println("+-------------------+-------------------+-------------------+");

                if (resultSet.next()) {
                    double amountDue = resultSet.getDouble("Amount_due");
                    double remainder = resultSet.getDouble("Remainder");
                    System.out.printf("| %-17d | %-17.2f | %-17.2f |%n", id, amountDue, remainder);
                } else {
                    System.out.println("| Няма данни за даденото ID |          |               |");
                }

                System.out.println("+-------------------+-------------------+-------------------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на справката.");
        }
    }
}

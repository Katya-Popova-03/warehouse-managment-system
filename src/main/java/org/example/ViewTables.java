package org.example;

import java.sql.*;

public class ViewTables {

    // Универсален метод за изпълнение на заявки и показване на резултати
    private static void executeAndPrintQuery(String query, String[] headers, String tableName) {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            printTableHeader(headers);

            while (resultSet.next()) {
                printTableRow(resultSet, headers.length);
            }

            printTableFooter(headers.length);

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при извличането на данни от таблицата '" + tableName + "'.");
        }
    }

    private static void printTableHeader(String[] headers) {
        String border = "+" + createRepeatedString("-", 17, headers.length); // използваме метода за повторение на низа
        System.out.println(border);
        System.out.println("| " + String.join(" | ", headers) + " |");
        System.out.println(border);
    }

    private static void printTableRow(ResultSet resultSet, int columnCount) throws SQLException {
        for (int i = 1; i <= columnCount; i++) {
            System.out.print("| " + String.format("%-17s", resultSet.getString(i)) + " ");
        }
        System.out.println("|");
    }

    private static void printTableFooter(int columnCount) {
        String border = "+" + createRepeatedString("-", 17, columnCount); // използваме метода за повторение на низа
        System.out.println(border);
    }

    // Метод за създаване на повторение на низ
    private static String createRepeatedString(String str, int length, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < length; j++) {
                sb.append(str); // добавяме символа за повторение
            }
        }
        return sb.toString();
    }

    // Методи за конкретни таблици
    public static void getAllProducts() {
        executeAndPrintQuery("SELECT * FROM Product",
                new String[]{"Product ID", "Model", "Characteristics", "Delivery Price", "Sale Price", "Category ID"},
                "Product");
    }

    public static void getAllCategories() {
        executeAndPrintQuery("SELECT * FROM Category",
                new String[]{"Category ID", "Name"},
                "Category");
    }

    public static void getAllDeliveries() {
        executeAndPrintQuery("SELECT * FROM Delivery",
                new String[]{"Delivery ID", "Date", "Distributor ID", "Warehouse ID"},
                "Delivery");
    }

    public static void getAllDistributors() {
        executeAndPrintQuery("SELECT * FROM Distributor",
                new String[]{"Distributor ID", "Name", "Bullstat", "Headquarters"},
                "Distributor");
    }

    public static void getAllSales() {
        executeAndPrintQuery("SELECT * FROM Sale",
                new String[]{"Sale ID", "Shop ID", "Warehouse ID", "Date", "Client ID"},
                "Sale");
    }

    public static void getAllClients() {
        executeAndPrintQuery("SELECT * FROM Client",
                new String[]{"Client ID", "Name"},
                "Client");
    }

    public static void getAllPayments() {
        executeAndPrintQuery("SELECT * FROM Payment",
                new String[]{"Payment ID", "Type", "Date", "Value", "Sale ID", "Delivery ID"},
                "Payment");
    }

    public static void getAllWarehouses() {
        executeAndPrintQuery("SELECT * FROM Warehouse",
                new String[]{"Warehouse ID", "Name", "Address"},
                "Warehouse");
    }

    public static void getAllCharging() {
        executeAndPrintQuery("SELECT * FROM Charging",
                new String[]{"Charging ID", "Date", "Warehouse ID", "Shop ID"},
                "Charging");
    }

    public static void getAllShops() {
        executeAndPrintQuery("SELECT * FROM Shop",
                new String[]{"Shop ID", "Name", "Address"},
                "Shop");
    }
}

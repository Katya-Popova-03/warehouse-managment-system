package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChargingManagment {

    // Метод за регистриране на ново зареждане с транзакции
    public static void registerNewCharging() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждане на основни данни за зареждането
        System.out.print("Въведете дата на зареждането (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        // Въвеждаме ID на склад и магазин
        System.out.print("Въведете ID на склада: ");
        Integer idWarehouse = scanner.nextInt();
        scanner.nextLine(); // Консумираме новия ред

        System.out.print("Въведете ID на магазина: ");
        Integer idShop = scanner.nextInt();
        scanner.nextLine(); // Консумираме новия ред

        // SQL заявка за добавяне на ново зареждане
        String chargingQuery = "INSERT INTO Charging (Date, IDShop, IDWarehouse) VALUES (?, ?, ?)";
        List<Integer> productIds = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Деактивиране на автокомита, за да контролираме кога да се потвърдят промените
            connection.setAutoCommit(false);

            try (PreparedStatement chargingStatement = connection.prepareStatement(chargingQuery, Statement.RETURN_GENERATED_KEYS)) {

                // Поставяне на стойностите за новото зареждане
                chargingStatement.setString(1, date);
                chargingStatement.setInt(2, idShop);  // Магазин
                chargingStatement.setInt(3, idWarehouse);  // Склад

                // Изпълняваме заявката за зареждането
                int rowsAffected = chargingStatement.executeUpdate();
                if (rowsAffected > 0) {
                    // Получаваме генерирания ID на зареждането
                    try (ResultSet generatedKeys = chargingStatement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int chargingId = generatedKeys.getInt(1);

                            // Въвеждаме продукти за новото зареждане
                            while (true) {
                                System.out.print("Въведете ID на продукт (или 'stop' за спиране): ");
                                String productInput = scanner.nextLine();
                                if (productInput.equalsIgnoreCase("stop")) {
                                    break;
                                }
                                int productId = Integer.parseInt(productInput);

                                // Проверка дали продуктът съществува в базата данни
                                String checkProductQuery = "SELECT Model FROM Product WHERE ID = ?";
                                try (PreparedStatement checkStatement = connection.prepareStatement(checkProductQuery)) {
                                    checkStatement.setInt(1, productId);
                                    ResultSet rs = checkStatement.executeQuery();
                                    if (!rs.next()) {
                                        System.out.println("Продукт с ID " + productId + " не съществува.");
                                        continue; // Пропускаме добавянето на невалиден продукт
                                    }
                                    String productName = rs.getString("Model"); // Извличаме името на продукта

                                    System.out.print("Въведете количество за продукта '" + productName + "': ");
                                    int quantity = scanner.nextInt();
                                    scanner.nextLine();  // Консумираме новия ред

                                    // Добавяме продукта и количеството в списъка
                                    productIds.add(productId);
                                    quantities.add(quantity);

                                    // Вмъкваме информацията за продукта в Charging_Product
                                    String chargingProductQuery = "INSERT INTO Charging_Product (IDCharging, IDProduct, Quantity) VALUES (?, ?, ?)";
                                    try (PreparedStatement chargingProductStatement = connection.prepareStatement(chargingProductQuery)) {
                                        chargingProductStatement.setInt(1, chargingId);
                                        chargingProductStatement.setInt(2, productId);
                                        chargingProductStatement.setInt(3, quantity);
                                        chargingProductStatement.executeUpdate();
                                    }
                                }
                            }

                            // След въвеждането на всички продукти, извеждаме данните за зареждането
                            System.out.println("Регистрирахте зареждане с ID: " + chargingId);
                            System.out.println("Продукти в това зареждане:");
                            for (int i = 0; i < productIds.size(); i++) {
                                // Извличаме имената на продуктите от базата данни
                                String productNameQuery = "SELECT Model FROM Product WHERE ID = ?";
                                try (PreparedStatement productNameStatement = connection.prepareStatement(productNameQuery)) {
                                    productNameStatement.setInt(1, productIds.get(i));
                                    try (ResultSet productNameResult = productNameStatement.executeQuery()) {
                                        if (productNameResult.next()) {
                                            String productName = productNameResult.getString("Model");
                                            System.out.println("Продукт: " + productName + ", Количество: " + quantities.get(i));
                                        }
                                    }
                                }
                            }

                            // Потвърдете транзакцията, ако всичко е успешно
                            connection.commit();
                        }
                    }
                }
            } catch (SQLException e) {
                // Ако има грешка, откатваме всички промени
                connection.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}

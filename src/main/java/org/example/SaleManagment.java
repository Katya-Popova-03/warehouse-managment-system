package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SaleManagment {

    // Метод за регистриране на нова продажба
    public static void registerNewSale() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждаме основни данни за продажбата
        System.out.print("Въведете дата на продажбата (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        System.out.print("Въведете ID на клиента: ");
        int idClient = scanner.nextInt();
        scanner.nextLine(); // Консумираме новия ред след int

        // Питаме потребителя дали продажбата е от магазин или склад
        System.out.println("Продажбата ли е от магазин или склад?");
        System.out.print("Въведете 'shop' за магазин или 'warehouse' за склад: ");
        String locationType = scanner.nextLine().toLowerCase();

        Integer idShop = null;
        Integer idWarehouse = null;

        // В зависимост от отговора задаваме ID-то на магазина или склада
        if (locationType.equals("shop")) {
            System.out.print("Въведете ID на магазина: ");
            idShop = scanner.nextInt();
            scanner.nextLine(); // Консумираме новия ред след int
        } else if (locationType.equals("warehouse")) {
            System.out.print("Въведете ID на склада: ");
            idWarehouse = scanner.nextInt();
            scanner.nextLine(); // Консумираме новия ред след int
        } else {
            System.out.println("Невалиден избор! Продажбата трябва да е от магазин или склад.");
            return; // Прекратяваме процеса, ако изборът не е валиден
        }

        // SQL заявка за добавяне на нова продажба
        String saleQuery = "INSERT INTO Sale (Date, IDClient, IDShop, IDWarehouse) VALUES (?, ?, ?, ?)";
        List<Integer> productIds = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false); // Изключваме автокомит, за да можем да контролираме транзакцията

            try (PreparedStatement saleStatement = connection.prepareStatement(saleQuery, Statement.RETURN_GENERATED_KEYS)) {
                // Поставяне на стойностите за новата продажба
                saleStatement.setString(1, date);
                saleStatement.setInt(2, idClient);
                saleStatement.setObject(3, idShop); // Може да бъде NULL
                saleStatement.setObject(4, idWarehouse); // Може да бъде NULL

                // Изпълняваме заявката
                int rowsAffected = saleStatement.executeUpdate();
                if (rowsAffected > 0) {
                    // Получаваме генерирания ID на продажбата
                    try (ResultSet generatedKeys = saleStatement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int saleId = generatedKeys.getInt(1);

                            // Въвеждаме продукти за новата продажба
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

                                    // Вмъкваме информацията за продукта в Sale_Product
                                    String saleProductQuery = "INSERT INTO Sale_Product (IDProduct, IDSale, Quantity) VALUES (?, ?, ?)";
                                    try (PreparedStatement saleProductStatement = connection.prepareStatement(saleProductQuery)) {
                                        saleProductStatement.setInt(1, productId);
                                        saleProductStatement.setInt(2, saleId);
                                        saleProductStatement.setInt(3, quantity);
                                        saleProductStatement.executeUpdate();
                                    }
                                }
                            }

                            // След въвеждането на всички продукти, извеждаме данните за продажбата
                            System.out.println("Регистрирахте продажба с ID: " + saleId);
                            System.out.println("Продукти в тази продажба:");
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
                // В случай на грешка, връщаме всички промени
                connection.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

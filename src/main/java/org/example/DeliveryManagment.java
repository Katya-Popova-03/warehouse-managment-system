package org.example;

import java.sql.*;
import java.util.Scanner;

public class DeliveryManagment {

    // Метод за регистриране на нова доставка с транзакции
    public static void registerNewDelivery() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждаме основни данни за доставката
        System.out.print("Въведете дата на доставката (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        System.out.print("Въведете ID на доставчика: ");
        int idDistributor = scanner.nextInt();

        System.out.print("Въведете ID на склада: ");
        int idWarehouse = scanner.nextInt();
        scanner.nextLine(); // Да консумира излишния нов ред след `nextInt()`

        // SQL заявка за добавяне на нова доставка
        String deliveryQuery = "INSERT INTO Delivery (Date, IDDistributor, IDWarehouse) VALUES (?, ?, ?)";

        // Изпълняваме заявката за добавяне на нова доставка
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Деактивираме автокомита, за да контролираме транзакцията
            connection.setAutoCommit(false);

            try (PreparedStatement deliveryStatement = connection.prepareStatement(deliveryQuery, Statement.RETURN_GENERATED_KEYS)) {
                // Поставяне на стойностите за новата доставка
                deliveryStatement.setString(1, date);
                deliveryStatement.setInt(2, idDistributor);
                deliveryStatement.setInt(3, idWarehouse);

                // Изпълняваме заявката
                int rowsAffected = deliveryStatement.executeUpdate();
                if (rowsAffected > 0) {
                    // Получаване на генерирания ID на доставката
                    try (ResultSet generatedKeys = deliveryStatement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int deliveryId = generatedKeys.getInt(1); // ID на новата доставка
                            System.out.println("Доставката е успешно добавена с ID: " + deliveryId);

                            // Добавяне на продуктите в таблицата Product_Delivery
                            addProductsToDelivery(connection, deliveryId);

                            // Потвърдете транзакцията
                            connection.commit();
                        }
                    }
                } else {
                    System.out.println("Грешка при добавянето на доставката.");
                    connection.rollback(); // Откат на транзакцията при грешка
                }

            } catch (SQLException e) {
                // Ако има грешка, правим откат на транзакцията
                connection.rollback();
                System.err.println("Грешка при регистрирането на новата доставка: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    // Метод за добавяне на продукти към доставката с транзакции
    private static void addProductsToDelivery(Connection connection, int deliveryId) {
        Scanner scanner = new Scanner(System.in);

        // Списък за събиране на имената на продуктите и техните количества
        StringBuilder productDetails = new StringBuilder();

        // Въпрос за добавяне на продукти
        while (true) {
            System.out.print("Въведете ID на продукта (или 'stop' за спиране): ");
            String productInput = scanner.nextLine();
            if (productInput.equalsIgnoreCase("stop")) {
                break;
            }

            try {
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

                    // Въведение на количеството на продукта
                    System.out.print("Въведете количество за продукта с ID " + productId + " (продукт: " + productName + "): ");
                    int quantity = scanner.nextInt();
                    scanner.nextLine(); // Консумиране на новия ред след въвеждането на число

                    if (quantity <= 0) {
                        System.out.println("Количеството трябва да бъде положително число.");
                        continue;
                    }

                    // SQL заявка за добавяне на продукт към доставката
                    String productDeliveryQuery = "INSERT INTO Product_Delivery (IDProduct, IDDelivery, Quantity) VALUES (?, ?, ?)";

                    try (PreparedStatement productDeliveryStatement = connection.prepareStatement(productDeliveryQuery)) {
                        productDeliveryStatement.setInt(1, productId);
                        productDeliveryStatement.setInt(2, deliveryId);
                        productDeliveryStatement.setInt(3, quantity);

                        // Изпълняване на заявката
                        productDeliveryStatement.executeUpdate();

                        // Добавяне на детайлите на продукта към списъка
                        productDetails.append(productName).append(" - Количество: ").append(quantity).append("\n");
                        System.out.println("Продуктът " + productName + " е успешно добавен към доставката.");

                    } catch (SQLException e) {
                        // Ако възникне грешка при добавяне на продукт, правим откат
                        try {
                            connection.rollback();
                        } catch (SQLException rollbackException) {
                            rollbackException.printStackTrace();
                        }
                        System.err.println("Грешка при добавяне на продукт към доставката: " + e.getMessage());
                        e.printStackTrace();
                    }
                }

            } catch (NumberFormatException | SQLException e) {
                System.out.println("Невалиден вход за ID на продукт. Моля, въведете валидно число или 'stop'.");
            }
        }

        // Ако имаме добавени продукти, извеждаме окончателното съобщение
        if (productDetails.length() > 0) {
            System.out.println("\nДоставката с ID " + deliveryId + " беше успешно регистрирана с продукти:\n" + productDetails.toString());
        } else {
            System.out.println("Няма добавени продукти към доставката.");
        }
    }
}

package org.example;

import java.sql.*;
import java.util.Scanner;

public class ProductManagment {

    // Метод за добавяне на нов продукт
    public static void registerNewProduct() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждаме информация за продукта
        System.out.println("Въведете модел на продукта: ");
        String model = scanner.nextLine();

        System.out.println("Въведете характеристики на продукта: ");
        String characteristics = scanner.nextLine();

        System.out.println("Въведете цена на доставка: ");
        double deliveryPrice = scanner.nextDouble();

        System.out.println("Въведете продажна цена: ");
        double salePrice = scanner.nextDouble();

        System.out.println("Въведете категория (ID на категория): ");
        int categoryId = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след nextInt()

        // SQL заявка за добавяне на нов продукт
        String query = "INSERT INTO Product (Model, Characteristics, DeliveryPrice, SalePrice, IDCategory) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                // Задаваме стойностите за PreparedStatement
                statement.setString(1, model);
                statement.setString(2, characteristics);
                statement.setDouble(3, deliveryPrice);
                statement.setDouble(4, salePrice);
                statement.setInt(5, categoryId);

                // Изпълняваме заявката и проверяваме дали е успешна
                int rowsAffected = statement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Продуктът беше успешно регистриран!");
                    // Потвърждаваме транзакцията
                    connection.commit();
                } else {
                    System.out.println("Грешка при регистрацията на продукта.");
                    // Отменяме транзакцията
                    connection.rollback();
                }
            } catch (SQLException e) {
                connection.rollback(); // Отменяме транзакцията при грешка
                System.err.println("Грешка при добавяне на продукт: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.err.println("Грешка при създаването на връзка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод за изтриване на продукт, като премахваме зависимите записи
    public static void deleteProduct() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждаме ID на продукта за изтриване
        System.out.print("Въведете ID на продукта, който искате да изтриете: ");
        int productId = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след nextInt()

        // Премахваме свързаните записи в зависимост от таблиците
        String[] dependentTables = {"charging_product", "product_delivery", "sale_product"};  // Добавете тук и други таблици, ако има
        String[] foreignKeys = {"IDProduct", "IDProduct", "IDProduct"};  // Външните ключове към `product`

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Започваме транзакцията
            connection.setAutoCommit(false);

            try {
                // Премахваме свързаните записи от зависимите таблици
                for (int i = 0; i < dependentTables.length; i++) {
                    String deleteQuery = "DELETE FROM " + dependentTables[i] + " WHERE " + foreignKeys[i] + " = ?";
                    try (PreparedStatement deleteStatement = connection.prepareStatement(deleteQuery)) {
                        deleteStatement.setInt(1, productId);
                        int rowsAffected = deleteStatement.executeUpdate();
                        if (rowsAffected > 0) {
                            System.out.println("Свързаните записи в таблицата " + dependentTables[i] + " бяха изтрити.");
                        } else {
                            System.out.println("Няма свързани записи в таблицата " + dependentTables[i] + ".");
                        }
                    } catch (SQLException e) {
                        connection.rollback(); // Отменяме транзакцията при грешка
                        System.err.println("Грешка при изтриването на записи от таблица " + dependentTables[i] + ": " + e.getMessage());
                        e.printStackTrace();
                        return;
                    }
                }

                // SQL заявка за изтриване на продукта
                String deleteProductQuery = "DELETE FROM Product WHERE ID = ?";
                try (PreparedStatement deleteProductStatement = connection.prepareStatement(deleteProductQuery)) {
                    deleteProductStatement.setInt(1, productId);
                    int rowsAffected = deleteProductStatement.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Продуктът беше успешно изтрит!");
                        // Потвърждаваме транзакцията
                        connection.commit();
                    } else {
                        System.out.println("Грешка! Няма продукт с такова ID.");
                        // Отменяме транзакцията
                        connection.rollback();
                    }
                } catch (SQLException e) {
                    connection.rollback(); // Отменяме транзакцията при грешка
                    System.err.println("Грешка при изтриването на продукта: " + e.getMessage());
                    e.printStackTrace();
                }

            } catch (SQLException e) {
                connection.rollback(); // Отменяме транзакцията при грешка
                System.err.println("Грешка при обработка на транзакцията: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (SQLException e) {
            System.err.println("Грешка при създаването на връзка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод за управление на продуктите (регистрация и изтриване)
    public static void manageProduct() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Изберете действие:");
        System.out.println("1 - Регистриране на нов продукт");
        System.out.println("2 - Изтриване на продукт");

        int choice = scanner.nextInt();

        if (choice == 1) {
            registerNewProduct();
        } else if (choice == 2) {
            deleteProduct();
        } else {
            System.out.println("Невалиден избор!");
        }
    }
}

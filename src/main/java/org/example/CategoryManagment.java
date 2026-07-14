package org.example;

import java.sql.*;
import java.util.Scanner;

public class CategoryManagment {

    // Метод за регистриране на нова категория с транзакции
    public static void registerNewCategory() {
        Scanner scanner = new Scanner(System.in);

        // Въвеждане на името на категорията
        System.out.print("Въведете име на категорията: ");
        String name = scanner.nextLine();

        // SQL заявка за добавяне на категория
        String query = "INSERT INTO Category (Name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Деактивиране на автокомита, за да контролираме кога да се потвърдят промените
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                // Поставяне на параметъра за името на категорията
                statement.setString(1, name);

                // Изпълняване на заявката
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected > 0) {
                    // Потвърдете транзакцията, ако категорията е успешно добавена
                    connection.commit();
                    System.out.println("Категорията е успешно добавена.");
                } else {
                    // Ако няма промени, откат на транзакцията
                    connection.rollback();
                    System.out.println("Грешка при добавянето на категорията.");
                }
            } catch (SQLException e) {
                // Възстановяване на всички промени, ако има грешка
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

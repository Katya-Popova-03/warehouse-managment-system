package org.example;

import java.sql.*;
import java.util.Scanner;

public class PaymentRegistration {

    public static void NewPayment() {
        Scanner scanner = new Scanner(System.in);

        // Step 1: Input for Sale or Delivery with validation
        int type = 0;
        while (true) {
            System.out.println("Въведете дали плащането е за продажба (1) или доставка (2): ");
            type = scanner.nextInt();

            // Validate input (must be 1 or 2)
            if (type == 1 || type == 2) {
                break;
            } else {
                System.out.println("Грешка! Моля, въведете 1 за продажба или 2 за доставка.");
            }
        }

        // Fetch the ID based on the type (Sale or Delivery)
        int id = 0;
        if (type == 1) {
            System.out.println("Въведете ID на продажба: ");
            id = scanner.nextInt();
        } else if (type == 2) {
            System.out.println("Въведете ID на доставка: ");
            id = scanner.nextInt();
        }

        // Step 2: Fetch the remaining amount from the existing method in another class based on type (Sale or Delivery)
        double remainingAmount = 0;
        if (type == 1) {
            remainingAmount = UnpaidAmountReport.getUnpaidAmountBySaleId(id);  // Use the method for sale
        } else if (type == 2) {
            remainingAmount = UnpaidAmountReport.getUnpaidAmountByDeliveryId(id);  // Use the method for delivery
        }

        // Step 3: Output the remaining amount for payment
        System.out.println("Сумата за плащане е: " + remainingAmount);

        // Step 4: Ask for payment type (one-time or installment)
        System.out.println("Въведете тип на плащането ('o' за еднократно, 'm' за разсрочено): ");
        char paymentType = scanner.next().charAt(0);

        // Start transaction
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // Start the transaction

            // Step 5: Handle one-time payment
            if (paymentType == 'o') {
                System.out.println("Въведете стойност на плащането: ");
                double instalmentValue = scanner.nextDouble();

                // Validate that the one-time payment value is correct
                if (instalmentValue != remainingAmount) {
                    System.out.println("Грешка! Стойността на еднократното плащане трябва да бъде точно " + remainingAmount);
                    connection.rollback(); // Rollback the transaction
                    return; // Exit if the amount is incorrect
                }

                // Insert payment record for one-time payment
                String paymentDate = java.time.LocalDate.now().toString();
                Integer saleOrDeliveryId = (type == 1) ? id : null; // Sale ID (use Integer for nullable)
                Integer deliveryId = (type == 2) ? id : null; // Delivery ID (use Integer for nullable)

                insertPayment(connection, paymentType, paymentDate, instalmentValue, saleOrDeliveryId, deliveryId);

                System.out.println("Плащането е успешно регистрирано.");

            }
            // Step 6: Handle installment payment
            else if (paymentType == 'm') {
                System.out.println("Въведете стойност на вноската: ");
                double installmentValue = scanner.nextDouble();

                // Check if the installment value exceeds the remaining amount
                if (installmentValue <= 0 || installmentValue > remainingAmount) {
                    System.out.println("Грешка! Стойността на вноската трябва да бъде по-малка от оставащата сума за плащане.");
                    connection.rollback(); // Rollback the transaction
                    return; // Exit if installment value is invalid
                }

                // Insert payment record for installment
                String paymentDate = java.time.LocalDate.now().toString();
                Integer saleOrDeliveryId = (type == 1) ? id : null; // Sale ID
                Integer deliveryId = (type == 2) ? id : null; // Delivery ID

                insertPayment(connection, paymentType, paymentDate, installmentValue, saleOrDeliveryId, deliveryId);

                // Recalculate remaining amount after installment payment
                remainingAmount -= installmentValue;
                System.out.println("Плащането е успешно регистрирано.");
                System.out.println("Оставаща сума за плащане: " + remainingAmount);
            } else {
                System.out.println("Грешка! Моля, въведете 'o' за еднократно или 'm' за разсрочено.");
                connection.rollback(); // Rollback the transaction
                return;
            }

            // Commit the transaction
            connection.commit();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Грешка при изпълнение на плащането. Транзакцията беше отменена.");
        }
    }

    // Insert the payment record into the database
    public static void insertPayment(Connection connection, char paymentType, String paymentDate, Double paymentValue, Integer saleId, Integer deliveryId) {
        String query = "INSERT INTO Payment (Type, Date, Value, IDSale, IDDelivery) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {

            // Handle check for one-time payment or installment
            statement.setString(1, String.valueOf(paymentType)); // 'o' for one-time or 'm' for installment
            statement.setString(2, paymentDate);

            if (paymentType == 'o') {
                statement.setNull(3, java.sql.Types.DECIMAL);  // NULL value for one-time payment
            } else if (paymentType == 'm') {
                statement.setDouble(3, paymentValue);  // Insert the installment value for 'm'
            }

            // Handle the nullable foreign keys
            if (saleId != null) {
                statement.setInt(4, saleId);
            } else {
                statement.setNull(4, java.sql.Types.INTEGER); // Sale ID can be null
            }

            if (deliveryId != null) {
                statement.setInt(5, deliveryId);
            } else {
                statement.setNull(5, java.sql.Types.INTEGER); // Delivery ID can be null
            }

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Плащането беше успешно регистрирано в базата данни.");
            } else {
                System.out.println("Грешка при записването на плащането в базата данни.");
            }

        } catch (SQLException e) {
            System.err.println("Грешка при вмъкване на плащането: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

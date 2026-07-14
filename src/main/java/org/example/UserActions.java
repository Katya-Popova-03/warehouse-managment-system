package org.example;

import java.util.Scanner;

public class UserActions {

    public static void userActions(Scanner scanner) {
        System.out.println("Изберете действие:");
        System.out.println("1. Регистриране");
        System.out.println("2. Преглед");

        int userChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (userChoice) {
            case 1:
                userInputActions(scanner);
                break;
            case 2:
                userViewActions(scanner);
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }

    // Действия за USER - Регистриране
    private static void userInputActions(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Регистриране на нова продажба");
        System.out.println("2. Регистриране на нова доставка");
        System.out.println("3. Регистриране на ново плащане");
        System.out.println("4. Регистриране на нов клиент");

        int inputChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (inputChoice) {
            case 1:
                SaleManagment.registerNewSale();
                break;
            case 2:
                DeliveryManagment.registerNewDelivery();
                break;
            case 3:
                PaymentRegistration.NewPayment();
                break;
            case 4:
                ClientManagment.registerClient();
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }

    // Действия за USER - Преглед
    private static void userViewActions(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Преглед на всички клиенти");
        System.out.println("2. Преглед на всички продажби");
        System.out.println("3. Преглед на всички доставки");
        System.out.println("4. Преглед на всички плащания");
        System.out.println("5. Преглед на всички категории");
        System.out.println("6. Преглед на всички дистрибутори");
        System.out.println("7. Преглед на всички зареждания");
        System.out.println("8. Преглед на всички магазини");
        System.out.println("9. Преглед на всички складове");

        int viewChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (viewChoice) {
            case 1:
                ViewTables.getAllClients();
                break;
            case 2:
                ViewTables.getAllSales();
                break;
            case 3:
                ViewTables.getAllDeliveries();
                break;
            case 4:
                ViewTables.getAllPayments();
                break;
            case 5:
                ViewTables.getAllCategories();
                break;
            case 6:
                ViewTables.getAllDistributors();
                break;
            case 7:
                ViewTables.getAllCharging();
                break;
            case 8:
                ViewTables.getAllWarehouses();
                break;
            case 9:
                ViewTables.getAllShops();
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }
}
package org.example;

import java.util.Scanner;

public class AdminActions {

    public static void adminActions(Scanner scanner) {
        System.out.println("Изберете действие:");
        System.out.println("1. Регистриране");
        System.out.println("2. Преглед");
        System.out.println("3. Справка");
        System.out.println("4. Изтриване");

        int adminChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (adminChoice) {
            case 1:
                adminInputActions(scanner);
                break;
            case 2:
                adminViewActions(scanner);
                break;
            case 3:
                generateReports(scanner);
                break;
            case 4:
                adminDeleteActions(scanner);
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }

    // Действия за ADMIN - Въвеждане
    private static void adminInputActions(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Регистриране на нова продажба");
        System.out.println("2. Регистриране на нова доставка");
        System.out.println("3. Регистриране на ново плащане");
        System.out.println("4. Регистриране на нов клиент");
        System.out.println("5. Регистриране на нов продукт");
        System.out.println("6. Регистриране на нова категория");
        System.out.println("7. Регистриране на нов дистрибутор");
        System.out.println("8. Регистриране на ново зареждане");
        System.out.println("9. Регистриране на нов магазин");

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
            case 5:
            ProductManagment.registerNewProduct();
                break;
            case 6:
               CategoryManagment.registerNewCategory();
                break;
            case 7:
               DistributorManagment.registerNewDistributor();
                break;
            case 8:
                ChargingManagment.registerNewCharging();
                break;
            case 9:
             ShopManagment.registerShop();
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }

    // Действия за ADMIN - Преглед
    private static void adminViewActions(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Преглед на всички клиенти");
        System.out.println("2. Преглед на всички продажби");
        System.out.println("3. Преглед на всички доставки");
        System.out.println("4. Преглед на всички плащания");
        System.out.println("5. Преглед на всички категории");
        System.out.println("6. Преглед на всички дистрибутори");
        System.out.println("7. Преглед на всички зареждания");
        System.out.println("8. Преглед на всички складове");
        System.out.println("9. Преглед на всички магазини");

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

    // Генериране на справки
    private static void generateReports(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Справка за неизплатени суми по доставки");
        System.out.println("2. Справка за неизплатени суми по продажби");
        System.out.println("3. Справка за стокови наличности по магазини");
        System.out.println("4. Справка за стокови наличности по складове");
        System.out.println("5. Справка за стокови наличности");

        int reportChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (reportChoice) {
            case 1:
                UnpaidAmountReport.generateUnpaidAmountReport();
                break;
            case 2:
                UnpaidAmountReport.generateUnpaidAmountSalesReport();
                break;
            case 3:
                InventoryReport.generateStockReport();
                break;
            case 4:
                InventoryReport.generateStockReportByWarehouse();
                break;
            case 5:
                InventoryReport.generateStockReportByProduct();
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }

    // Действия за ADMIN - Изтриване
    private static void adminDeleteActions(Scanner scanner) {
        System.out.println("Изберете опция:");
        System.out.println("1. Изтриване на клиент");
        System.out.println("2. Изтриване на магазин");
        System.out.println("3. Изтриване на склад");
        System.out.println("4. Изтриване на дистрибутор");
        System.out.println("5. Изтриване на продукт");

        int deleteChoice = scanner.nextInt();
        scanner.nextLine(); // Почиства буфера след int

        switch (deleteChoice) {
            case 1:
                ClientManagment.deleteClient();
                break;
            case 2:
                ShopManagment.deleteShop();
                break;
            case 3:
                WarehouseManagment.deleteWarehouse();
                break;
            case 4:
                DistributorManagment.deleteDistributor();
                break;
            case 5:
                ProductManagment.deleteProduct();
                break;
            default:
                System.out.println("Невалиден избор.");
                break;
        }
    }
}


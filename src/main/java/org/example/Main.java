package org.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // Свързване с базата данни
            DatabaseConnection.getConnection();
            System.out.println("Свързването с базата данни беше успешно!");
        } catch (Exception e) {
            System.out.println("Грешка при свързването с базата данни: " + e.getMessage());
            return; // Прекратяваме програмата ако не можем да се свържем с базата данни
        }

        Scanner scanner = new Scanner(System.in);

        // Влизане на потребителя
        System.out.println("Влезте в системата: ");
        System.out.print("Потребителско име: ");
        String username = scanner.nextLine();  // Четене на потребителско име
        System.out.print("Парола: ");
        String password = scanner.nextLine();  // Четене на парола

        boolean loggedIn = UserManagment.loginUser(username, password);
        if (loggedIn) {
            String role = UserManagment.getUserRole(username);
            System.out.println("Влязохте като: " + role);

            // Цикъл за действия докато не се въведе "stop"
            boolean running = true;
            while (running) {
                System.out.println("Изберете действие (въведете 'stop' за изход):");

                // Избор на действия в зависимост от ролята
                if (role.equals("USER")) {
                    UserActions.userActions(scanner);  // Потребителски действия
                } else if (role.equals("ADMIN")) {
                    AdminActions.adminActions(scanner);  // Административни действия
                }

                // Проверка за изход
                System.out.print("Желаете ли да извършите друго действие? (stop за изход, всяко друго за продължаване): ");
                String action = scanner.nextLine();  // Четене на нова команда от потребителя

                // За да избегнем проблема с "NoSuchElementException", изчистваме буфера
                if (action.equalsIgnoreCase("stop")) {
                    running = false;  // Прекратяваме цикъла
                    System.out.println("Изход от системата...");
                }
            }
        } else {
            System.out.println("Невалидно потребителско име или парола.");
        }

        scanner.close();
    }
}

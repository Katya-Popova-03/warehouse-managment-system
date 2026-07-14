package org.example;

public class AccessControl {
    public static boolean hasPermission(String username, String operation, String table) {
        String role = UserManagment.getUserRole(username);

        if ("ADMIN".equals(role)) {
            // Администраторът има пълни права
            return true;
        } else if ("USER".equals(role)) {
            // Потребителят има права само за INSERT в определени таблици
            if (operation.equals("INSERT") && (table.equals("Sale") || table.equals("Delivery") || table.equals("Payment") || table.equals("Client"))) {
                return true;
            } else if (operation.equals("SELECT")) {
                return true;  // Потребителят може да гледа всички таблици
            }
        }

        return false;
    }

}

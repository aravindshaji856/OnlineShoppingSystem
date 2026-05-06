package com.shopping;

import com.shopping.ui.LoginMenu;
import com.shopping.util.DBConnection;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("\n\n----------------WELCOME TO ONLINE SHOPPING SYSTEM!-------------");
        

        // Test DB connection 
        if (DBConnection.getConnection() == null) {
            System.out.println("\n  ERROR: Could not connect to database!");
            return;
        }

        System.out.println("  Database connected successfully!");

        Scanner sc = new Scanner(System.in);
        new LoginMenu(sc).show();

        DBConnection.closeConnection();
        sc.close();
    }
}

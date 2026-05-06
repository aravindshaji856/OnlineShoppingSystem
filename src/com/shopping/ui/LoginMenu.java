package com.shopping.ui;

import com.shopping.dao.UserDAO;
import com.shopping.model.User;

import java.util.Scanner;

public class LoginMenu {
    private final UserDAO userDAO = new UserDAO();
    private final Scanner sc;

    public LoginMenu(Scanner sc) {
        this.sc = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n----------------------------------------");
            System.out.println("    ONLINE SHOPPING SYSTEM");
            System.out.println("------------------------------------------");
            System.out.println("  1. Login");
            System.out.println("  2. Register as Customer");
            System.out.println("  0. Exit");
            System.out.print("\n  Enter choice: ");

            String input = sc.nextLine().trim();
            switch (input) {
                case "1": doLogin(); 
                          break;
                case "2": doRegister();
                          break;
                case "0":
                          running = false;
                          System.out.println("\n  Thank you for using Online Shopping System. Goodbye!\n");
                          break;
                default:
                          System.out.println("  Invalid choice. Please enter 0, 1, or 2.");
            }
        }
    }

    private void doLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("  Username: ");
        String username = sc.nextLine().trim();
        System.out.print("  Password: ");
        String password = sc.nextLine().trim();

        User user = userDAO.login(username, password);

        if (user == null) {
            System.out.println("  Invalid username or password. Please try again.");
            return;
        }

        System.out.println("  Login successful! Role: " + user.getRole().toUpperCase());

        if (user.getRole().equals("admin")) {
            new AdminMenu(user, sc).show();
        } else {
            new CustomerMenu(user, sc).show();
        }
    }

    private void doRegister() {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");

        System.out.print("  Full Name   : ");
        String fullName = sc.nextLine().trim();

        System.out.print("  Username    : ");
        String username = sc.nextLine().trim();

        if (userDAO.usernameExists(username)) {
            System.out.println("  Username already taken! Please choose another.");
            return;
        }

        System.out.print("  Password    : ");
        String password = sc.nextLine().trim();

        System.out.print("  Email       : ");
        String email = sc.nextLine().trim();

        System.out.print("  Phone       : ");
        String phone = sc.nextLine().trim();

        System.out.print("  Address     : ");
        String address = sc.nextLine().trim();

        // Basic validation
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            System.out.println("  Full Name, Username, Password and Email are required!");
            return;
        }
        if (password.length() < 4) {
            System.out.println("  Password must be at least 4 characters.");
            return;
        }

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setAddress(address);

        if (userDAO.register(newUser)) {
            System.out.println("  Registration successful! You can now login with username: " + username);
        } else {
            System.out.println("  Registration failed. Email might already be in use.");
        }
    }
}

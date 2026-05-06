package com.shopping.ui;

import com.shopping.dao.*;
import com.shopping.model.*;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final User currentUser;
    private final ProductDAO  productDAO  = new ProductDAO();
    private final OrderDAO    orderDAO    = new OrderDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final Scanner sc;

    public AdminMenu(User user, Scanner sc) {
        this.currentUser = user;
        this.sc = sc;
    }

    public void show() {
        System.out.println("\n  Welcome, Admin " + currentUser.getFullName() + "!");
        boolean running = true;
        while (running) {
            System.out.println("\n--------------------------------------");
            System.out.println("           ADMIN MENU");
            System.out.println("----------------------------------------");
            System.out.println("  --- Product Management ---");
            System.out.println("  1. View All Products");
            System.out.println("  2. View Products by Category");
            System.out.println("  3. Add New Product");
            System.out.println("  4. Update Product");
            System.out.println("  5. Delete Product");
            System.out.println("  --- Sales & Reports ---");
            System.out.println("  6. View All Orders");
            System.out.println("  7. Sales Report - Last Week");
            System.out.println("  8. Sales Report - Last Month");
            System.out.println("  9. Sales Report - Last Quarter");
            System.out.println(" 10. Sales Report - Last Year");
            System.out.println("  --- Other ---");
            System.out.println(" 11. View Customer Feedback");
            System.out.println("  0. Logout");
            System.out.print("\n  Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1:  viewAllProducts(); 
                         break;
                case 2:  viewByCategory(); 
                         break;
                case 3:  addProduct();
                         break;
                case 4:  updateProduct();
                         break;
                case 5:  deleteProduct();
                         break;
                case 6:  viewAllOrders();
                         break;
                case 7:  orderDAO.printSalesReport("week");
                         break;
                case 8:  orderDAO.printSalesReport("month");
                         break;
                case 9:  orderDAO.printSalesReport("quarter");
                         break;
                case 10: orderDAO.printSalesReport("year");
                         break;
                case 11: feedbackDAO.viewAllFeedback();
                         break;
                case 0:  running = false; 
                         System.out.println("  Logging out....");
                         break;
                default: System.out.println("  Invalid choice!");
            }
        }
    }

    private void viewAllProducts() {
        List<Product> products = productDAO.getAllProducts();
        System.out.println("\n----------- ALL PRODUCTS -----------");
        if (products.isEmpty()) {
            System.out.println("  No products found.");
        } else {
            System.out.printf("  %-5s | %-30s | %-15s | %-12s | %-6s | %s%n",
                "ID", "Name", "Category", "Price (Rs.)", "QOH", "Description");
            System.out.println("  " + "-".repeat(105));
            for (Product p : products) {
                System.out.printf("  %-5d | %-30s | %-15s | %-12.2f | %-6d | %s%n",
                    p.getProductId(), p.getProductName(), p.getCategoryName(),
                    p.getPrice(), p.getQoh(), p.getDescription());
            }
        }
        System.out.println("--------------------------------");
    }

    private void viewByCategory() {
        List<String[]> cats = productDAO.getAllCategories();
        System.out.println("\n  --- Categories ---");
        for (String[] c : cats)
            System.out.println("  " + c[0] + ". " + c[1]);
        System.out.print("  Select category number: ");
        int catId = readInt();
        List<Product> products = productDAO.getProductsByCategory(catId);
        String catName = cats.stream()
            .filter(c -> c[0].equals(String.valueOf(catId)))
            .map(c -> c[1]).findFirst().orElse("Unknown");

        System.out.println("\n---------- " + catName.toUpperCase() + " ----------");
        if (products.isEmpty()) {
            System.out.println("  No products in this category.");
        } else {
            System.out.printf("  %-5s | %-30s | %-12s | %-6s | %s%n",
                "ID", "Name", "Price (Rs.)", "QOH", "Description");
            System.out.println("  " + "-".repeat(90));
            for (Product p : products) {
                System.out.printf("  %-5d | %-30s | %-12.2f | %-6d | %s%n",
                    p.getProductId(), p.getProductName(),
                    p.getPrice(), p.getQoh(), p.getDescription());
            }
        }
    }

    private void addProduct() {
        System.out.println("\n--- Add New Product ---");
        List<String[]> cats = productDAO.getAllCategories();
        for (String[] c : cats)
            System.out.println("  " + c[0] + ". " + c[1]);
        System.out.print("  Select Category ID: ");
        int catId = readInt();

        System.out.print("  Product Name: ");
        String name = sc.nextLine().trim();
        System.out.print("  Description : ");
        String desc = sc.nextLine().trim();
        System.out.print("  Price (Rs.) : ");
        double price = readDouble();
        System.out.print("  QOH (Stock) : ");
        int qoh = readInt();

        if (name.isEmpty()) { 
        	System.out.println("  Name cannot be empty.");
        	return;
        	}

        Product p = new Product();
        p.setProductName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setQoh(qoh);
        p.setCategoryId(catId);

        if (productDAO.addProduct(p))
            System.out.println("  Product added successfully!");
        else
            System.out.println("  Failed to add product.");
    }

    private void updateProduct() {
        System.out.print("  Enter Product ID to update: ");
        int pid = readInt();
        Product p = productDAO.getProductById(pid);
        if (p == null) { 
        	System.out.println("  Product not found!"); 
        	return;
        	}

        System.out.println("  Current details: " + p);
        System.out.println("  (Press Enter to keep current value)");

        System.out.print("  New Name [" + p.getProductName() + "]: ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) p.setProductName(name);

        System.out.print("  New Description [" + p.getDescription() + "]: ");
        String desc = sc.nextLine().trim();
        if (!desc.isEmpty()) p.setDescription(desc);

        System.out.print("  New Price [" + p.getPrice() + "]: ");
        String priceStr = sc.nextLine().trim();
        if (!priceStr.isEmpty()) {
            try { p.setPrice(Double.parseDouble(priceStr)); 
            } catch (NumberFormatException e) {}
        }

        System.out.print("  New QOH [" + p.getQoh() + "]: ");
        String qohStr = sc.nextLine().trim();
        if (!qohStr.isEmpty()) {
            try { 
            	p.setQoh(Integer.parseInt(qohStr));
            	} catch (NumberFormatException e) {}
        }

        List<String[]> cats = productDAO.getAllCategories();
        System.out.println("  Categories:");
        for (String[] c : cats) System.out.println("    " + c[0] + ". " + c[1]);
        System.out.print("  New Category ID [" + p.getCategoryId() + "]: ");
        String catStr = sc.nextLine().trim();
        if (!catStr.isEmpty()) {
            try { p.setCategoryId(Integer.parseInt(catStr)); } catch (NumberFormatException e) {}
        }

        if (productDAO.updateProduct(p))
            System.out.println("  Product updated successfully!");
        else
            System.out.println("  Update failed.");
    }

    private void deleteProduct() {
        System.out.print("  Enter Product ID to delete: ");
        int pid = readInt();
        Product p = productDAO.getProductById(pid);
        if (p == null) { System.out.println("  Product not found!"); return; }

        System.out.println("  Product: " + p.getProductName());
        System.out.print("  Are you sure you want to DELETE this product? (yes/no): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println("  Deletion cancelled.");
            return;
        }

        if (productDAO.deleteProduct(pid))
            System.out.println("  Product deleted successfully!");
        else
            System.out.println("  Deletion failed. Product may be linked to existing orders.");
    }

    private void viewAllOrders() {
        List<Order> orders = orderDAO.getAllOrders();
        System.out.println("\n---------- ALL ORDERS ----------");
        if (orders.isEmpty()) {
            System.out.println("  No orders found.");
        } else {
            for (Order o : orders) {
                System.out.println("  " + o);
                System.out.print("  View items of this order? (yes/no): ");
                if (sc.nextLine().trim().equalsIgnoreCase("yes"))
                    orderDAO.printOrderDetails(o.getOrderId());
            }
        }
        System.out.println("-----------------------------");
    }

    private int readInt() {
        try { 
        	return Integer.parseInt(sc.nextLine().trim());
        	}
        catch (NumberFormatException e) {
        	return -1;
        	}
    }

    private double readDouble() {
        try {
        	return Double.parseDouble(sc.nextLine().trim());
        	}
        catch (NumberFormatException e) {
        	return 0.0; 
        	}
    }
}

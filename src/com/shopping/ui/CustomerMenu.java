package com.shopping.ui;
import com.shopping.dao.*;
import com.shopping.model.*;

import java.util.List;
import java.util.Scanner;

public class CustomerMenu {
    private final User currentUser;
    private final ProductDAO productDAO = new ProductDAO();
    private final CartDAO    cartDAO    = new CartDAO();
    private final OrderDAO   orderDAO   = new OrderDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final Scanner sc;

    public CustomerMenu(User user, Scanner sc) {
        this.currentUser = user;
        this.sc = sc;
    }

    public void show() {
        System.out.println("\n  Welcome, " + currentUser.getFullName() + "!");
        boolean running = true;
        while (running) {
            System.out.println("\n-------------------------------------");
            System.out.println("         CUSTOMER MENU");
            System.out.println("---------------------------------------");
            System.out.println("  1. Browse Products (All)");
            System.out.println("  2. Browse Products by Category");
            System.out.println("  3. Search Products");
            System.out.println("  4. View Shopping Cart");
            System.out.println("  5. Add Product to Cart");
            System.out.println("  6. Remove Product from Cart");
            System.out.println("  7. Place Order (from Cart)");
            System.out.println("  8. View My Orders");
            System.out.println("  9. Cancel an Order");
            System.out.println(" 10. Send Feedback");
            System.out.println("  0. Logout");
            System.out.print("\n  Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1:  browseAllProducts(); 
                         break;
                case 2:  browseByCategory(); 
                         break;
                case 3:  searchProducts(); 
                         break;
                case 4:  viewCart();
                         break;
                case 5:  addToCart(); 
                         break;
                case 6:  removeFromCart();
                         break;
                case 7:  placeOrder(); 
                         break;
                case 8:  viewOrders();
                         break;
                case 9:  cancelOrder();
                         break;
                case 10: sendFeedback(); 
                         break;
                case 0:  running = false;
                         System.out.println("  Logged out.");
                         break;
                default: System.out.println("  Invalid choice!");
            }
        }
    }

    private void browseAllProducts() {
        List<Product> products = productDAO.getAllProducts();
        printProductsTable(products, "ALL PRODUCTS");
    }

    private void browseByCategory() {
        List<String[]> cats = productDAO.getAllCategories();
        System.out.println("\n  --- Categories ---");
        for (String[] c : cats)
            System.out.println("  " + c[0] + ". " + c[1]);
        System.out.print("  Select category number: ");
        int catId = readInt();
        List<Product> products = productDAO.getProductsByCategory(catId);
        String catName = cats.stream().filter(c -> c[0].equals(String.valueOf(catId))).map(c -> c[1]).findFirst().orElse("Unknown");
        printProductsTable(products, catName.toUpperCase() + " PRODUCTS");
    }

    private void searchProducts() {
        System.out.print("  Enter search keyword: ");
        String keyword = sc.nextLine();
        List<Product> products = productDAO.searchProducts(keyword);
        printProductsTable(products, "SEARCH RESULTS FOR: \"" + keyword + "\"");
    }

    private void viewCart() {
        List<CartItem> items = cartDAO.getCartItems(currentUser.getUserId());
        System.out.println("\n---------- YOUR SHOPPING CART ----------");
        if (items.isEmpty()) {
            System.out.println("  Cart is empty.");
        } else {
            for (CartItem item : items)
                System.out.println("  " + item);
            System.out.printf("  %n  Total: Rs.%.2f%n", cartDAO.getCartTotal(currentUser.getUserId()));
        }
        System.out.println("------------------------------------------");
    }

    private void addToCart() {
        System.out.print("  Enter Product ID to add: ");
        int pid = readInt();
        Product p = productDAO.getProductById(pid);
        if (p == null) {
        	System.out.println("  Product not found!");
        	return;
        	}
        if (p.getQoh() == 0) {
        	System.out.println("  Product is out of stock!");
        	return; 
        	}

        System.out.println("  Product: " + p.getProductName() + " | Price: Rs." + p.getPrice() + " | Stock: " + p.getQoh());
        System.out.print("  Enter quantity: ");
        int qty = readInt();
        if (qty <= 0) { 
        	System.out.println("  Invalid quantity.");
        	return; 
        	}
        if (qty > p.getQoh()) {
        	System.out.println("  Only " + p.getQoh() + " in stock!");
        	return;
        	}

        if (cartDAO.addToCart(currentUser.getUserId(), pid, qty))
            System.out.println("  Added to cart successfully!");
        else
            System.out.println("  Failed to add to cart.");
    }

    private void removeFromCart() {
        viewCart();
        List<CartItem> items = cartDAO.getCartItems(currentUser.getUserId());
        if (items.isEmpty())
        	return;
        System.out.print("  Enter Cart ID to remove: ");
        int cartId = readInt();
        if (cartDAO.removeFromCart(cartId, currentUser.getUserId()))
            System.out.println("  Item removed from cart!");
        else
            System.out.println("  Cart item not found or does not belong to you.");
    }

    private void placeOrder() {
        List<CartItem> items = cartDAO.getCartItems(currentUser.getUserId());
        if (items.isEmpty()) {
            System.out.println("  Your cart is empty! Add items first.");
            return;
        }
        viewCart();
        double total = cartDAO.getCartTotal(currentUser.getUserId());
        System.out.printf("  Total Amount: Rs.%.2f%n", total);
        System.out.print("  Confirm order? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) { 
        	System.out.println("  Order cancelled.");
        	return;
        	}

        if (orderDAO.placeOrder(currentUser.getUserId(), items, total)) {
            cartDAO.clearCart(currentUser.getUserId());
            System.out.println("  *** Order placed successfully! Thank you for shopping! ***");
        } else {
            System.out.println("  Order placement failed. Please try again.");
        }
    }

    private void viewOrders() {
        List<Order> orders = orderDAO.getOrdersByUser(currentUser.getUserId());
        System.out.println("\n------------- YOUR ORDERS ----------------");
        if (orders.isEmpty()) {
            System.out.println("  No orders found.");
        } else {
            for (Order o : orders) {
                System.out.println("  " + o);
                System.out.print("  View items? (yes/no): ");
                if (sc.nextLine().trim().equalsIgnoreCase("yes"))
                    orderDAO.printOrderDetails(o.getOrderId());
            }
        }
    }

    private void cancelOrder() {
        List<Order> orders = orderDAO.getOrdersByUser(currentUser.getUserId());
        if (orders.isEmpty()) { 
        	System.out.println("  No orders to cancel."); 
        	return; 
        	}
        System.out.println("\n  Your Orders:");
        for (Order o : orders) System.out.println("  " + o);
        System.out.print("  Enter Order ID to cancel: ");
        int orderId = readInt();
        System.out.print("  Are you sure? (yes/no): ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
        	System.out.println("  Cancelled.");
        	return;
        	}

        if (orderDAO.cancelOrder(orderId, currentUser.getUserId()))
            System.out.println("  Order #" + orderId + " has been cancelled.");
        else
            System.out.println("  Failed to cancel order.");
    }

    private void sendFeedback() {
        System.out.print("  Subject: ");
        String subject = sc.nextLine();
        System.out.print("  Message: ");
        String message = sc.nextLine();
        if (message.trim().isEmpty()) {
        	System.out.println("  Message cannot be empty.");
        	return;
        	}
        if (feedbackDAO.submitFeedback(currentUser.getUserId(), subject, message))
            System.out.println("  Feedback submitted successfully! Thank you.");
        else
            System.out.println("  Failed to submit feedback.");
    }

    private void printProductsTable(List<Product> products, String title) {
        System.out.println("\n---------- " + title + " ----------");
        if (products.isEmpty()) {
            System.out.println("  No products found.");
        } else {
            System.out.printf("  %-5s | %-30s | %-15s | %-12s | %-6s | %s%n",
                "ID", "Name", "Category", "Price (Rs.)", "Stock", "Description");
            System.out.println("  " + "-".repeat(100));
            for (Product p : products) {
                System.out.printf("  %-5d | %-30s | %-15s | %-12.2f | %-6d | %s%n",
                    p.getProductId(), p.getProductName(), p.getCategoryName(),
                    p.getPrice(), p.getQoh(), p.getDescription());
            }
        }
        System.out.println("=".repeat(50));
    }

    private int readInt() {
        try {
            int val = Integer.parseInt(sc.nextLine().trim());
            return val;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

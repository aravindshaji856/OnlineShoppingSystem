package com.shopping.dao;
import com.shopping.model.CartItem;
import com.shopping.model.Order;
import com.shopping.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    // Place order from cart items
    public boolean placeOrder(int userId, List<CartItem> cartItems, double totalAmount) {
        String orderSql = "INSERT INTO orders (user_id, total_amount) VALUES (?, ?)";
        String itemSql  = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        String qohSql   = "UPDATE products SET qoh = qoh - ? WHERE product_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 

            // Insert order
            PreparedStatement orderPs = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderPs.setInt(1, userId);
            orderPs.setDouble(2, totalAmount);
            orderPs.executeUpdate();

            ResultSet generatedKeys = orderPs.getGeneratedKeys();
            if (!generatedKeys.next()) throw new SQLException("Order creation failed");
            int orderId = generatedKeys.getInt(1);

            // Insert each item and update QOH
            PreparedStatement itemPs = conn.prepareStatement(itemSql);
            PreparedStatement qohPs  = conn.prepareStatement(qohSql);

            for (CartItem item : cartItems) {
                itemPs.setInt(1, orderId);
                itemPs.setInt(2, item.getProductId());
                itemPs.setInt(3, item.getQuantity());
                itemPs.setDouble(4, item.getPrice());
                itemPs.executeUpdate();

                qohPs.setInt(1, item.getQuantity());
                qohPs.setInt(2, item.getProductId());
                qohPs.executeUpdate();
            }

            conn.commit(); 
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            System.out.println("Order placement failed: " + e.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    // Get all orders for a customer
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("user_id"),
                    rs.getDouble("total_amount"),
                    rs.getTimestamp("order_date"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    // Canceling an order
    public boolean cancelOrder(int orderId, int userId) {
        String checkSql = "SELECT * FROM orders WHERE order_id = ? AND user_id = ?";
        String itemsSql = "SELECT * FROM order_items WHERE order_id = ?";
        String restoreQoh = "UPDATE products SET qoh = qoh + ? WHERE product_id = ?";
        String deleteItems = "DELETE FROM order_items WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();

            
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, orderId);
            checkPs.setInt(2, userId);
            if (!checkPs.executeQuery().next()) {
                System.out.println("  Order not found or does not belong to you.");
                return false;
            }

            conn.setAutoCommit(false);

            // Restore QOH
            PreparedStatement itemsPs = conn.prepareStatement(itemsSql);
            itemsPs.setInt(1, orderId);
            ResultSet rs = itemsPs.executeQuery();
            PreparedStatement restorePs = conn.prepareStatement(restoreQoh);
            while (rs.next()) {
                restorePs.setInt(1, rs.getInt("quantity"));
                restorePs.setInt(2, rs.getInt("product_id"));
                restorePs.executeUpdate();
            }

            // Delete order items then order
            PreparedStatement delItems = conn.prepareStatement(deleteItems);
            delItems.setInt(1, orderId);
            delItems.executeUpdate();

            PreparedStatement delOrder = conn.prepareStatement(deleteOrder);
            delOrder.setInt(1, orderId);
            delOrder.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            System.out.println("Cancel order failed: " + e.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    // View items of a specific order
    public void printOrderDetails(int orderId) {
        String sql = "SELECT oi.*, p.product_name FROM order_items oi " +
                     "JOIN products p ON oi.product_id = p.product_id WHERE oi.order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n  --- Items in Order #" + orderId + " ---");
            while (rs.next()) {
                System.out.printf("  %-30s | Qty: %-3d | Unit Price: Rs.%-8.2f | Subtotal: Rs.%.2f%n",
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    rs.getDouble("unit_price"),
                    rs.getInt("quantity") * rs.getDouble("unit_price"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    
    //  ADMIN SALES REPORTS
    

    public void printSalesReport(String period) {
        String dateFilter;
        switch (period.toLowerCase()) {
            case "week":    dateFilter = "o.order_date >= DATE_SUB(NOW(), INTERVAL 1 WEEK)"; break;
            case "month":   dateFilter = "o.order_date >= DATE_SUB(NOW(), INTERVAL 1 MONTH)"; break;
            case "quarter": dateFilter = "o.order_date >= DATE_SUB(NOW(), INTERVAL 3 MONTH)"; break;
            case "year":    dateFilter = "o.order_date >= DATE_SUB(NOW(), INTERVAL 1 YEAR)"; break;
            default:        dateFilter = "1=1"; break;
        }

        System.out.println("\n---------- SALES REPORT (" + period.toUpperCase() + ") ----------");

        // Product-wise sales
        String productSql = "SELECT p.product_name, SUM(oi.quantity) AS total_qty, " +
                            "SUM(oi.quantity * oi.unit_price) AS revenue " +
                            "FROM order_items oi " +
                            "JOIN orders o ON oi.order_id = o.order_id " +
                            "JOIN products p ON oi.product_id = p.product_id " +
                            "WHERE " + dateFilter + " " +
                            "GROUP BY p.product_id ORDER BY revenue DESC";

        System.out.println("\n--- Product-Wise Sales ---");
        System.out.printf("%-32s | %-10s | %s%n", "Product", "Units Sold", "Revenue");
        System.out.println("-".repeat(62));
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(productSql)) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-32s | %-10d | Rs.%.2f%n",
                    rs.getString("product_name"),
                    rs.getInt("total_qty"),
                    rs.getDouble("revenue"));
            }
            if (!any) System.out.println("  No sales data for this period.");
        } catch (SQLException e) { e.printStackTrace(); }

        // Category-wise sales
        String catSql = "SELECT c.category_name, SUM(oi.quantity) AS total_qty, " +
                        "SUM(oi.quantity * oi.unit_price) AS revenue " +
                        "FROM order_items oi " +
                        "JOIN orders o ON oi.order_id = o.order_id " +
                        "JOIN products p ON oi.product_id = p.product_id " +
                        "JOIN categories c ON p.category_id = c.category_id " +
                        "WHERE " + dateFilter + " " +
                        "GROUP BY c.category_id ORDER BY revenue DESC";

        System.out.println("\n--- Category-Wise Sales ---");
        System.out.printf("%-20s | %-10s | %s%n", "Category", "Units Sold", "Revenue");
        System.out.println("-".repeat(50));
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(catSql)) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-20s | %-10d | Rs.%.2f%n",
                    rs.getString("category_name"),
                    rs.getInt("total_qty"),
                    rs.getDouble("revenue"));
            }
            if (!any) System.out.println("  No sales data for this period.");
        } catch (SQLException e) { e.printStackTrace(); }

        System.out.println("=".repeat(50));
    }

    // View all orders -->admin
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name FROM orders o JOIN users u ON o.user_id = u.user_id ORDER BY o.order_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("order_id"),
                    rs.getInt("user_id"),
                    rs.getDouble("total_amount"),
                    rs.getTimestamp("order_date"),
                    rs.getString("status")
                );
                orders.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }
}

package com.shopping.dao;
import com.shopping.util.DBConnection;

import java.sql.*;

public class FeedbackDAO {
    public boolean submitFeedback(int userId, String subject, String message) {
        String sql = "INSERT INTO feedback (user_id, subject, message) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, subject);
            ps.setString(3, message);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public void viewAllFeedback() {
        String sql = "SELECT f.*, u.full_name FROM feedback f JOIN users u ON f.user_id = u.user_id ORDER BY f.submitted_at DESC";
        System.out.println("\n-----------  CUSTOMER FEEDBACKS -------------");
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.println("  From     : " + rs.getString("full_name"));
                System.out.println("  Subject  : " + rs.getString("subject"));
                System.out.println("  Message  : " + rs.getString("message"));
                System.out.println("  Date     : " + rs.getTimestamp("submitted_at"));
                System.out.println("  " + "-".repeat(50));
            }
            if (!any) System.out.println("  No feedback received yet.");
        } catch (SQLException e) { e.printStackTrace(); }
        System.out.println("=".repeat(45));
    }
}

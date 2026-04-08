package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import net.proteanit.sql.DbUtils;

public class config {

    // ================= SESSION =================
    public static class Session {
        public static int userId;
        public static String email;
        public static String name;
        public static String role;

        public static void clear() {
            userId = 0;
            email = null;
            name = null;
            role = null;
        }
    }

    // ================= DB CONNECTION (SQLITE) =================
    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection("jdbc:sqlite:database.db");
            System.out.println("Connection Successful");
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return con;
    }

    // ================= ADD RECORD =================
    public void addRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }

            pstmt.executeUpdate();
            System.out.println("Record Added Successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
    }

    // ================= EMAIL DUPLICATION CHECK =================
    public boolean emailExists(String email) {

        String sql = "SELECT 1 FROM tbl_accounts WHERE email = ?";

        try (Connection conn = connectDB();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            return rs.next(); // true if email exists

        } catch (SQLException e) {
            System.out.println("Email check error: " + e.getMessage());
            return false;
        }
    }

    // ================= LOGIN SIMPLE =================
    // LOGIN BY EMAIL AND PASSWORD
public boolean checkLogin(String email, String password) {
    String sql = "SELECT * FROM tbl_accounts WHERE email=? AND password=? AND status='Active'";
    
    try (Connection conn = connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setString(1, email);
        ps.setString(2, password);
        
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            // store session
            Session.userId = rs.getInt("u_id");
            Session.email = rs.getString("email");
            Session.name = rs.getString("name");
            Session.role = rs.getString("role");
            return true;
        }
        
    } catch (SQLException e) {
        System.out.println("Login Error: " + e.getMessage());
    }
    
    return false;
}


    // ================= LOGIN WITH VALIDATION =================
    public String loginWithValidation(String name, String email, String password) {

        String sql = "SELECT * FROM tbl_accounts WHERE name = ? AND email = ?";

        try (Connection conn = connectDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return "User does not exist";
            }

            if (!rs.getString("password").equals(password)) {
                return "Invalid password";
            }

            if (!rs.getString("status").equalsIgnoreCase("Active")) {
                return "Deactivated";
            }

            Session.userId = rs.getInt("u_id");
            Session.email = rs.getString("email");
            Session.name = rs.getString("name");
            Session.role = rs.getString("role");

            return Session.role;

        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
            return "Error";
        }
    }

    // ================= AUTHENTICATE GENERIC =================
    public boolean authenticate(String sql, Object... values) {

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.out.println("Authentication Error: " + e.getMessage());
            return false;
        }
    }

    // ================= DISPLAY DATA =================
    public void displayData(String sql, javax.swing.JTable table) {

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            table.setModel(DbUtils.resultSetToTableModel(rs));

        } catch (SQLException e) {
            System.out.println("Display Error: " + e.getMessage());
        }
    }
    
}

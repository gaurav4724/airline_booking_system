package com.airbooker.dao;

import com.airbooker.model.User;
import com.airbooker.util.DBConnection;
import com.airbooker.util.PasswordUtil;

import java.sql.*;

public class UserDAO {

    public User login(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String stored = rs.getString("password");
                if (PasswordUtil.verifyPassword(password, stored)) {
                    return map(rs);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean register(String username, String password, String email, String phone) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users(username,password,email,phone,role) VALUES(?,?,?,?,'USER')"
            );
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hashPassword(password));
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean verifyUserEmail(String username, String email) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT user_id FROM users WHERE username=? AND email=?");
            ps.setString(1, username);
            ps.setString(2, email);
            return ps.executeQuery().next();
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean resetPassword(String username, String newPassword) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE users SET password=? WHERE username=?");
            ps.setString(1, PasswordUtil.hashPassword(newPassword));
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean usernameExists(String username) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT user_id FROM users WHERE username=?");
            ps.setString(1, username);
            return ps.executeQuery().next();
        } catch (Exception e) { return false; }
    }

    public int getTotalUsers() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM users WHERE role='USER'");
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        try { u.setPhone(rs.getString("phone")); } catch (Exception ignored) {}
        u.setRole(rs.getString("role"));
        return u;
    }
}

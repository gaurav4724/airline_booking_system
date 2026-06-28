package com.airbooker.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    // ─── CHANGE ONLY THESE 3 LINES IF NEEDED ───────────────────────────────
    private static final String DB_NAME  = "airbooker_pro";
    private static final String USER     = "root";
    private static final String PASSWORD = "Vm@?2004";   // <── apna password yahan
    // ───────────────────────────────────────────────────────────────────────

    private static final String URL =
        "jdbc:mysql://localhost:3306/" + DB_NAME
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&serverTimezone=UTC"
        + "&useUnicode=true"
        + "&characterEncoding=UTF-8"
        + "&autoReconnect=true";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Returns null on success, or an error message string on failure.
     * Used by Main.java to show a friendly error dialog.
     */
    public static String testConnection() {
        try (Connection con = getConnection()) {
            if (con != null && !con.isClosed()) return null; // SUCCESS
            return "Connection returned null.";
        } catch (ClassNotFoundException e) {
            return "MySQL JDBC Driver not found in classpath!\n"
                 + "Please add mysql-connector-j-8.0.33.jar to your project libraries.";
        } catch (java.sql.SQLException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("Access denied")) {
                return "Access Denied!\nUsername or Password galat hai.\n\n"
                     + "DBConnection.java mein check karo:\n"
                     + "  USER     = \"" + USER + "\"\n"
                     + "  PASSWORD = \"" + PASSWORD + "\"\n\n"
                     + "MySQL error: " + msg;
            }
            if (msg != null && (msg.contains("Unknown database") || msg.contains("doesn't exist"))) {
                return "Database '" + DB_NAME + "' exist nahi karta!\n\n"
                     + "MySQL Workbench mein yeh query run karo:\n"
                     + "  source airbooker_pro.sql\n\n"
                     + "MySQL error: " + msg;
            }
            if (msg != null && msg.contains("Communications link failure")) {
                return "MySQL Server se connect nahi ho pa raha!\n\n"
                     + "Check karo:\n"
                     + "  • MySQL Server running hai? (Services check karo)\n"
                     + "  • Port 3306 open hai?\n\n"
                     + "MySQL error: " + msg;
            }
            return "Database connection failed!\n\nMySQL error: " + msg;
        } catch (Exception e) {
            return "Unexpected error: " + e.getMessage();
        }
    }
}

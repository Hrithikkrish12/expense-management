package com.expense.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — thin singleton wrapper around JDBC.
 *
 * NOT using a full connection pool (like HikariCP) to keep dependencies minimal.
 * For production, swap getConnection() with a DataSource from JNDI or HikariCP.
 *
 * Config is read from system properties so you can inject them without
 * recompiling:  -Ddb.url=... -Ddb.user=... -Ddb.password=...
 * Defaults fall back to localhost/expense_db/root.
 */
public class DBConnection {

    private static final String URL  = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/expense_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
    private static final String USER = System.getProperty("db.user",     "root");
    private static final String PASS = System.getProperty("db.password", "mysql");

    static {
        try {
            // Force driver registration (needed for older JDBC setups)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "MySQL JDBC driver not found on classpath. Add mysql-connector-j jar.\n" + e.getMessage());
        }
    }

    private DBConnection() {}

    /**
     * Returns a fresh connection each call.
     * Caller is responsible for closing it (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

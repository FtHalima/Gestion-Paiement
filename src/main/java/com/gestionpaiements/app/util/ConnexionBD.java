package com.gestionpaiements.app.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class to obtain a database connection using JDBC.
 * Connection details are read from src/main/resources/config.properties.
 */
public class ConnexionBD {

    private static final String PROPERTIES_FILE = "/config.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream input = ConnexionBD.class.getResourceAsStream(PROPERTIES_FILE)) {
            Properties prop = new Properties();
            if (input == null) {
                System.err.println("Unable to find config.properties");
            } else {
                prop.load(input);
                url = prop.getProperty("db.url");
                user = prop.getProperty("db.user");
                password = prop.getProperty("db.password");
            }
            prop.load(input);
            url = prop.getProperty("db.url");
            user = prop.getProperty("db.user");
            password = prop.getProperty("db.password");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private ConnexionBD() {
        // Prevent instantiation
    }

    /**
     * Returns a new database connection.
     *
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        if (url == null || user == null || password == null) {
            throw new SQLException("Database connection properties not properly initialized.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
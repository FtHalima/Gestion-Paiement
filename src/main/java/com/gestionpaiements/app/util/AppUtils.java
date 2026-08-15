package com.gestionpaiements.app.util;

/**
 * Utility functions for the application.
 */
public class AppUtils {
    private AppUtils() { /* prevent instantiation */ }

    public static String hashPassword(String password) {
        // Using jBCrypt
        return org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
    }

    public static boolean checkPassword(String password, String hashed) {
        if (password == null || hashed == null) return false;
        return org.mindrot.jbcrypt.BCrypt.checkpw(password, hashed);
    }
}
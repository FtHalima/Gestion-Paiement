package com.gestionpaiements.app;

import javafx.application.Application;

/**
 * Launcher class that does NOT extend javafx.application.Application.
 * It serves as the main entry point for both spring-boot:run and javafx:run,
 * delegating to the actual JavaFX Application (MainApp).
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
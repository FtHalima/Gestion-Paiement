package com.gestionpaiements.app;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * JavaFX Application that boots the Spring context.
 * The Spring context is initialized in the {@code init()} method and
 * closed when the application stops.
 */
public class MainApp extends Application {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() {
        // Initialize Spring Boot context
        this.applicationContext = new SpringApplicationBuilder()
                .sources(gestionpaiementsApplication.class) // main Spring Boot class
                .run(getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void start(Stage primaryStage) {
        // Retrieve a JavaFX root node from Spring context (could be a FXMLLoader bean)
        // For simplicity we create a basic label here; replace with your UI logic.
        Parent root = applicationContext.getBean("rootPane", Parent.class);
        if (root == null) {
            // fallback if bean not defined
            root = new javafx.scene.control.Label("Spring + JavaFX is running!");
        }

        primaryStage.setTitle("Gestion des Paiements");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Close Spring context
        if (applicationContext != null) {
            applicationContext.close();
        }
    }

    /**
     * Stub Spring Boot main class to allow SpringApplicationBuilder.sources.
     * Replace with your actual @SpringBootApplication class if you have one.
     */
    // This inner class is just a placeholder; you can move it to its own file.
    @org.springframework.boot.autoconfigure.SpringBootApplication
    public static class gestionpaiementsApplication {
        // Intentionally empty; Spring Boot will scan this package and sub-packages
    }
}
package com.gestionpaiements.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.net.URL;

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
        try {
            // Load the login FXML file
            URL fxmlUrl = getClass().getResource("/com/gestionpaiements/app/fxml/login.fxml");
            System.out.println("getClass().getResource URL: " + fxmlUrl);
            if (fxmlUrl == null) {
                fxmlUrl = getClass().getClassLoader().getResource("com/gestionpaiements/app/fxml/login.fxml");
                System.out.println("ClassLoader getResource URL: " + fxmlUrl);
            }
            if (fxmlUrl == null) {
                throw new IllegalStateException("Impossible de trouver le fichier FXML : /com/gestionpaiements/app/fxml/login.fxml");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            // Use Spring's application context as controller factory
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            primaryStage.setTitle("Gestion des Paiements - Connexion");
            primaryStage.setScene(new Scene(root, 300, 200));
            primaryStage.show();
            System.out.println("JavaFX stage shown.");
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback UI if FXML cannot be loaded
            javafx.scene.control.Label label = new javafx.scene.control.Label("Erreur de chargement de l'interface : " + e.getMessage());
            primaryStage.setScene(new Scene(label, 400, 100));
            primaryStage.show();
        }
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
package com.gestionpaiements.app.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

/**
 * Controller for the main application view.
 */
@Component
public class MainViewController {

    @Autowired
    private ConfigurableApplicationContext applicationContext;

    @FXML
    private BorderPane rootLayout;

    @FXML
    private Button lotsButton;

    @FXML
    private void handleLots() {
        try {
            URL lotsUrl = getClass().getResource("/com/gestionpaiements/app/fxml/ListeLotsView.fxml");
            if (lotsUrl == null) {
                lotsUrl = getClass().getClassLoader().getResource("com/gestionpaiements/app/fxml/ListeLotsView.fxml");
            }
            if (lotsUrl == null) {
                System.err.println("Cannot find ListeLotsView.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(lotsUrl);
            loader.setControllerFactory(applicationContext::getBean);
            BorderPane lotsView = loader.load();

            // Give the lots view controller a reference to this main controller for navigation back
            ListeLotsController lotsController = loader.getController();
            lotsController.setMainViewController(this);

            rootLayout.setCenter(lotsView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets any node as the center of the main layout.
     */
    public void setCenter(Node node) {
        rootLayout.setCenter(node);
    }

    /**
     * Loads the detail view for a given lot and shows it in the center.
     */
    public void showDetailLot(com.gestionpaiements.app.model.Lot lot) {
        try {
            URL detailUrl = getClass().getResource("/com/gestionpaiements/app/fxml/DetailLotView.fxml");
            if (detailUrl == null) {
                detailUrl = getClass().getClassLoader().getResource("com/gestionpaiements/app/fxml/DetailLotView.fxml");
            }
            if (detailUrl == null) {
                System.err.println("Cannot find DetailLotView.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(detailUrl);
            loader.setControllerFactory(applicationContext::getBean);
            Parent detailView = loader.load();

            // Pass the lot to the detail controller
            DetailLotController detailController = loader.getController();
            detailController.setLot(lot);
            // Also give detail controller a reference to this main controller for navigation to formulaire
            detailController.setMainViewController(this);

            rootLayout.setCenter(detailView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads a view from the given FXML path using the Spring application context as controller factory.
     *
     * @param fxmlPath path to the FXML file, e.g. "/com/gestionpaiements/app/fxml/SomeView.fxml"
     * @return the root node of the loaded view
     * @throws IOException if loading fails
     */
    public Parent loadView(String fxmlPath) throws IOException {
        URL url = getClass().getResource(fxmlPath);
        if (url == null) {
            url = getClass().getClassLoader().getResource(fxmlPath.substring(1)); // remove leading slash if present
        }
        if (url == null) {
            throw new IllegalStateException("Cannot find FXML file: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(url);
        loader.setControllerFactory(applicationContext::getBean);
        return loader.load();
    }

    /**
     * Returns the Spring application context.
     */
    public ConfigurableApplicationContext getApplicationContext() {
        return applicationContext;
    }
}
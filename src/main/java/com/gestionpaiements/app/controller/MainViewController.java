package com.gestionpaiements.app.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
            rootLayout.setCenter(lotsView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
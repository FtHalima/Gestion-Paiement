package com.gestionpaiements.app.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import org.springframework.stereotype.Component;
import com.gestionpaiements.app.model.Lot;

/**
 * Controller for the list of lots view.
 */
@Component
public class ListeLotsController {

    @FXML
    private TableView<Lot> lotsTable; // Lot model exists

    @FXML
    private Button nouveauLotButton;

    @FXML
    private void handleNouveauLot() {
        // TODO: open a form to create a new lot
        System.out.println("Nouveau lot button clicked");
        // For now, just show an alert perhaps
        // We could use Alert but avoid UI blocking; just print.
    }
}
package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Lot;
import com.gestionpaiements.app.model.Paiement;
import com.gestionpaiements.app.model.Paiement.TypePaiement;
import com.gestionpaiements.app.service.PaiementService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.Parent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the detail lot view.
 */
@Component
public class DetailLotController {

    private final PaiementService paiementService;

    @FXML
    private Label lotNameLabel;

    @FXML
    private TableView<Paiement> paiementsTable;

    @FXML
    private Button ajouterPaiementButton;

    // Observable list for payments
    private ObservableList<Paiement> paiementsObservable = FXCollections.observableArrayList();

    private Lot currentLot;
    private MainViewController mainViewController;

    @Autowired
    public DetailLotController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @FXML
    public void initialize() {
        // Initialize table with empty list
        paiementsTable.setItems(paiementsObservable);
    }

    /** Called by MainViewController to set the lot and load its payments. */
    public void setLot(Lot lot) {
        this.currentLot = lot;
        if (lot == null) {
            lotNameLabel.setText("Lot inconnu");
            paiementsObservable.clear();
            return;
        }
        lotNameLabel.setText("Lot : " + lot.getNomLot());
        // Load payments for this lot
        paiementsObservable.setAll(paiementService.listerParLot(lot.getIdLot()));
    }

    /** Called by MainViewController to set reference for navigation. */
    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    @FXML
    private void handleAjouterPaiement() {
        if (currentLot == null) {
            System.err.println("No lot selected");
            return;
        }
        // Dialog to choose payment type
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Vacataire",
                "Vacataire", "Heure Supplémentaire", "Déplacement");
        dialog.setTitle("Type de paiement");
        dialog.setHeaderText("Sélectionnez le type de paiement à ajouter");
        dialog.setContentText("Type : ");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String choice = result.get();
            TypePaiement type = null;
            switch (choice) {
                case "Vacataire":
                    type = TypePaiement.VACATAIRE;
                    break;
                case "Heure Supplémentaire":
                    type = TypePaiement.HEURE_SUP;
                    break;
                case "Déplacement":
                    type = TypePaiement.DEPLACEMENT;
                    break;
            }
            if (type != null && mainViewController != null) {
                try {
                    // Load the formulaire view using MainViewController's loader
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionpaiements/app/fxml/FormulairePaiementView.fxml"));
                    loader.setControllerFactory(mainViewController.getApplicationContext()::getBean);
                    Parent formView = loader.load();

                    FormulairePaiementController formController = loader.getController();
                    formController.initData(currentLot, type);
                    // Give form controller a reference to main controller for navigation back
                    formController.setMainViewController(mainViewController);

                    mainViewController.setCenter(formView);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
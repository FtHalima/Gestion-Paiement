package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Lot;
import com.gestionpaiements.app.model.Paiement;
import com.gestionpaiements.app.model.Paiement.TypePaiement;
import com.gestionpaiements.app.model.Professeur;
import com.gestionpaiements.app.service.PaiementService;
import com.gestionpaiements.app.service.ProfesseurService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Controller for the payment form view.
 */
@Component
public class FormulairePaiementController {

    private final PaiementService paiementService;
    private final ProfesseurService professeurService;

    @FXML
    private Label lotLabel;

    @FXML
    private ComboBox<Professeur> professeurComboBox;

    @FXML
    private Label typeLabel;

    @FXML
    private TextField nombreHeuresField;

    @FXML
    private TextField tauxField;

    @FXML
    private TextField tauxIrField;

    private Lot currentLot;
    private TypePaiement currentType;
    private MainViewController mainViewController;

    @Autowired
    public FormulairePaiementController(PaiementService paiementService,
                                        ProfesseurService professeurService) {
        this.paiementService = paiementService;
        this.professeurService = professeurService;
    }

    @FXML
    public void initialize() {
        // Load professors into combo box
        ObservableList<Professeur> profs = FXCollections.observableArrayList(professeurService.listerTous());
        professeurComboBox.setItems(profs);
        professeurComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Professeur item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNom() + " " + item.getPrenom());
                }
            }
        });
        professeurComboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Professeur item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNom() + " " + item.getPrenom());
                }
            }
        });
    }

    /**
     * Called by DetailLotController to pass lot and selected payment type.
     */
    public void initData(Lot lot, TypePaiement type) {
        this.currentLot = lot;
        this.currentType = type;
        if (lot != null) {
            lotLabel.setText(lot.getNomLot());
        }
        if (type != null) {
            typeLabel.setText(type.getLibelle());
        }
    }

    /** Called by MainViewController to set reference for navigation. */
    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    @FXML
    private void handleEnregistrer() {
        try {
            // Validate required fields
            Professeur selectedProf = professeurComboBox.getSelectionModel().getSelectedItem();
            if (selectedProf == null) {
                showError("Veuillez sélectionner un professeur.");
                return;
            }
            String nombreHeuresText = nombreHeuresField.getText().trim();
            String tauxText = tauxField.getText().trim();
            String tauxIrText = tauxIrField.getText().trim();

            if (nombreHeuresText.isEmpty() || tauxText.isEmpty()) {
                showError("Nombre d'heures et taux sont obligatoires.");
                return;
            }

            double nombreHeures = Double.parseDouble(nombreHeuresText);
            double taux = Double.parseDouble(tauxText);
            double tauxIr = tauxIrText.isEmpty() ? 0.0 : Double.parseDouble(tauxIrText);

            // Create Paiement
            Paiement paiement = new Paiement();
            paiement.setLot(currentLot);
            paiement.setProfesseur(selectedProf);
            paiement.setTypePaiement(currentType);
            paiement.setNombreHeures(nombreHeures);
            paiement.setTaux(taux);
            paiement.setTauxIr(tauxIr);

            // Save and calculate
            Paiement saved = paiementService.calculerEtEnregistrer(paiement);

            // Show success
            showInfo("Paiement enregistré avec succès (ID: " + saved.getIdPaiement() + ").");

            // Optionally clear form or go back
            // Go back to detail view of the lot
            if (mainViewController != null && currentLot != null) {
                mainViewController.showDetailLot(currentLot);
            }
        } catch (NumberFormatException ex) {
            showError("Veuillez entrer des valeurs numériques valides pour les heures, taux et taux IR.");
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Erreur lors de l'enregistrement : " + ex.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {
        // Return to detail view
        if (mainViewController != null && currentLot != null) {
            mainViewController.showDetailLot(currentLot);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
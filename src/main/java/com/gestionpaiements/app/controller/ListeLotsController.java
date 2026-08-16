package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Lot;
import com.gestionpaiements.app.model.Utilisateur;
import com.gestionpaiements.app.service.LotService;
import com.gestionpaiements.app.util.SessionUtilisateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Controller for the list of lots view.
 */
@Component
public class ListeLotsController {

    private final LotService lotService;
    private final SessionUtilisateur sessionUtilisateur;
    private MainViewController mainViewController;

    @FXML
    private TableView<Lot> lotsTable;

    @FXML
    private Button nouveauLotButton;

    // Observable list to hold lots for the TableView
    private ObservableList<Lot> lotsObservable = FXCollections.observableArrayList();

    @Autowired
    public ListeLotsController(LotService lotService,
                               SessionUtilisateur sessionUtilisateur) {
        this.lotService = lotService;
        this.sessionUtilisateur = sessionUtilisateur;
    }

    /** Called by MainViewController after loading the view to set up navigation back. */
    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    @FXML
    public void initialize() {
        // Load all lots from DB and put them into the observable list
        lotsObservable.setAll(lotService.listerTousLesLots());
        lotsTable.setItems(lotsObservable);

        // Double-click on a lot to see its details
        lotsTable.setOnMouseClicked((MouseEvent event) -> {
            if (event.getClickCount() == 2 && lotsTable.getSelectionModel().getSelectedItem() != null) {
                Lot lot = lotsTable.getSelectionModel().getSelectedItem();
                if (mainViewController != null) {
                    mainViewController.showDetailLot(lot);
                }
            }
        });
    }

    @FXML
    private void handleNouveauLot() {
        Utilisateur utilisateurConnecte = sessionUtilisateur.getUtilisateurConnecte();
        if (utilisateurConnecte == null) {
            // No user connected; should not happen if navigation is correct
            System.err.println("Aucun utilisateur connecté dans la session.");
            return;
        }

        // Create a new lot with auto-generated name and current user
        Lot nouveauLot = lotService.creerNouveauLot(utilisateurConnecte.getIdUtilisateur());
        // Add to the observable list so TableView updates automatically
        lotsObservable.add(nouveauLot);
        // Optionally scroll to the newly added item
        lotsTable.scrollTo(nouveauLot);
    }
}
package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Utilisateur;
import com.gestionpaiements.app.service.UtilisateurService;
import com.gestionpaiements.app.util.SessionUtilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

/**
 * Contrôleur Spring du formulaire de connexion.
 */
@Component
public class LoginController {

    private final UtilisateurService utilisateurService;
    private final ConfigurableApplicationContext applicationContext;
    private final SessionUtilisateur sessionUtilisateur;

    @Autowired
    public LoginController(UtilisateurService utilisateurService,
                           ConfigurableApplicationContext applicationContext,
                           SessionUtilisateur sessionUtilisateur) {
        this.utilisateurService = utilisateurService;
        this.applicationContext = applicationContext;
        this.sessionUtilisateur = sessionUtilisateur;
    }

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private void handleLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();
        Utilisateur utilisateur = utilisateurService.authentifier(login, password);
        if (utilisateur != null) {
            // Store connected user in session
            sessionUtilisateur.setUtilisateurConnecte(utilisateur);

            // Close login window
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.close();

            // Load main view
            try {
                URL mainUrl = getClass().getResource("/com/gestionpaiements/app/fxml/MainView.fxml");
                if (mainUrl == null) {
                    mainUrl = getClass().getClassLoader().getResource("com/gestionpaiements/app/fxml/MainView.fxml");
                }
                if (mainUrl == null) {
                    throw new IllegalStateException("Impossible de trouver le fichier FXML : /com/gestionpaiements/app/fxml/MainView.fxml");
                }
                FXMLLoader loader = new FXMLLoader(mainUrl);
                loader.setControllerFactory(applicationContext::getBean);
                Parent root = loader.load();

                Stage mainStage = new Stage();
                mainStage.setTitle("Gestion des Paiements - Menu Principal");
                mainStage.setScene(new javafx.scene.Scene(root, 800, 600));
                mainStage.show();
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Impossible de charger l'interface principale : " + e.getMessage());
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Erreur d'authentification");
            alert.setHeaderText(null);
            alert.setContentText("Login ou mot de passe incorrect");
            alert.showAndWait();
        }
    }
}
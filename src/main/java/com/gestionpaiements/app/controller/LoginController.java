package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Utilisateur;
import com.gestionpaiements.app.service.UtilisateurService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Contrôleur Spring du formulaire de connexion.
 */
@Component
public class LoginController {

    private final UtilisateurService utilisateurService;

    @Autowired
    public LoginController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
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
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Connexion réussie");
            alert.setHeaderText(null);
            alert.setContentText("Connexion réussie, bienvenue " + login);
            alert.showAndWait();
            // TODO: navigation vers l'écran principal
        } else {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Erreur d'authentification");
            alert.setHeaderText(null);
            alert.setContentText("Login ou mot de passe incorrect");
            alert.showAndWait();
        }
    }

    // Optionnel : appelée automatiquement après l'injection des dépendances et le chargement du FXML
    // @PostConstruct
    // public void initialize() {
    //     // logique d'initialisation si nécessaire
    // }
}
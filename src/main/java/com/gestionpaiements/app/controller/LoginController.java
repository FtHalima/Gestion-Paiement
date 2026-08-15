package com.gestionpaiements.app.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.stereotype.Component;

/**
 * Contrôleur Spring du formulaire de connexion.
 */
@Component
public class LoginController {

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
        // Pour l'instant, on affiche simplement dans la console.
        System.out.println("Tentative de connexion : login = " + login + ", password = " + password);
        // TODO: appeler un service d'authentification (UtilisateurService) et gérer le résultat.
    }

    // Optionnel : appelée automatiquement après l'injection des dépendances et le chargement du FXML
    // @PostConstruct
    // public void initialize() {
    //     // logique d'initialisation si nécessaire
    // }
}
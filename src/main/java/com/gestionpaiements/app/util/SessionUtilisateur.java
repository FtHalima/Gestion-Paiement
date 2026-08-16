package com.gestionpaiements.app.util;

import com.gestionpaiements.app.model.Utilisateur;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Bean singleton qui garde en mémoire l'utilisateur actuellement connecté.
 */
@Component
@Scope("singleton")
public class SessionUtilisateur {

    private Utilisateur utilisateurConnecte;

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void setUtilisateurConnecte(Utilisateur utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
    }
}
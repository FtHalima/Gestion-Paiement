package com.gestionpaiements.app.service;

import com.gestionpaiements.app.model.Utilisateur;
import com.gestionpaiements.app.dao.UtilisateurRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    public Utilisateur authentifier(String login, String password) {
        return utilisateurRepository.findByNomUtilisateur(login)
                .filter(u -> BCrypt.checkpw(password, u.getMotDePasse()))
                .orElse(null);
    }
}
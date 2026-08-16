package com.gestionpaiements.app.service;

import com.gestionpaiements.app.dao.ProfesseurRepository;
import com.gestionpaiements.app.model.Professeur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing professors.
 */
@Service
public class ProfesseurService {

    private final ProfesseurRepository professeurRepository;

    public ProfesseurService(ProfesseurRepository professeurRepository) {
        this.professeurRepository = professeurRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Professeur> rechercherParCinPpr(String cin, String ppr) {
        return professeurRepository.findByCinAndPpr(cin, ppr);
    }

    /**
     * Crée le professeur s'il n'existe pas (via cin+ppr), sinon renvoie l'existant.
     *
     * @param p Professeur à créer ou récupérer
     * @return Professeur persistant (avec ID)
     */
    @Transactional
    public Professeur creerOuRecuperer(Professeur p) {
        Optional<Professeur> existing = rechercherParCinPpr(p.getCin(), p.getPpr());
        if (existing.isPresent()) {
            return existing.get();
        }
        // nouveau professeur
        return professeurRepository.save(p);
    }

    @Transactional(readOnly = true)
    public List<Professeur> listerTous() {
        return professeurRepository.findAll();
    }
}
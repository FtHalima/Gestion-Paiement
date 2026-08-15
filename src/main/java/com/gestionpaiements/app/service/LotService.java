package com.gestionpaiements.app.service;

import com.gestionpaiements.app.dao.LotRepository;
import com.gestionpaiements.app.dao.UtilisateurRepository;
import com.gestionpaiements.app.model.Lot;
import com.gestionpaiements.app.model.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class LotService {

    private final LotRepository lotRepository;
    private final UtilisateurRepository utilisateurRepository;

    public LotService(LotRepository lotRepository,
                      UtilisateurRepository utilisateurRepository) {
        this.lotRepository = lotRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public Lot creerNouveauLot(Long idUtilisateur) {
        Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable avec id: " + idUtilisateur));

        Lot lot = new Lot();
        // nom auto-généré : Lot_yyyyMMdd_HHmmss
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        lot.setNomLot("Lot_" + timestamp);
        lot.setDateCreation(LocalDateTime.now().toLocalDate());
        lot.setUtilisateur(utilisateur);

        return lotRepository.save(lot);
    }

    @Transactional(readOnly = true)
    public java.util.List<Lot> listerTousLesLots() {
        return lotRepository.findAll();
    }
}
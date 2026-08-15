package com.gestionpaiements.app.service;

import com.gestionpaiements.app.dao.PaiementRepository;
import com.gestionpaiements.app.model.Paiement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;

    public PaiementService(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    /**
     * Calcule les montants brut, IR et net puis sauvegarde le paiement.
     *
     * @param p Paiement à enregistrer (id peut être null pour nouvel enregistrement)
     * @return Paiement sauvegardé avec les champs calculés et l'ID généré
     */
    @Transactional
    public Paiement calculerEtEnregistrer(Paiement p) {
        if (p.getTaux() == null || p.getNombreHeures() == null) {
            throw new IllegalArgumentException("Taux et nombre d'heures doivent être renseignés pour le calcul.");
        }
        double montantBrut = p.getTaux() * p.getNombreHeures();
        p.setMontantBrut(montantBrut);

        double tauxIr = p.getTauxIr() != null ? p.getTauxIr() : 0.0;
        double retenueIr = montantBrut * (tauxIr / 100.0);
        p.setRetenueIr(retenueIr);

        double montantNet = montantBrut - retenueIr;
        p.setMontantNet(montantNet);

        return paiementRepository.save(p);
    }

    @Transactional(readOnly = true)
    public java.util.List<Paiement> listerParLot(Long idLot) {
        return paiementRepository.findByLot_IdLot(idLot);
    }

    @Transactional(readOnly = true)
    public java.util.List<Paiement> listerTout() {
        return paiementRepository.findAllOrderByDatePaiementDesc();
    }
}
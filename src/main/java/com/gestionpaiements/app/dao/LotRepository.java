package com.gestionpaiements.app.dao;

import com.gestionpaiements.app.model.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotRepository extends JpaRepository<Lot, Long> {
    // Custom method to get payments by lot could be done via PaiementRepository
    // but we can add a method here if needed: List<Paiement> findByLotId(Long lotId);
}
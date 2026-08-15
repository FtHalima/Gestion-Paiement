package com.gestionpaiements.app.dao;

import com.gestionpaiements.app.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Find payments by lot id (property name is idLot in Lot)
    List<Paiement> findByLot_IdLot(Long lotId);

    // Find all payments ordered by datePaiement descending (for export)
    @Query("SELECT p FROM Paiement p ORDER BY p.datePaiement DESC")
    List<Paiement> findAllOrderByDatePaiementDesc();

    // Already provided by JpaRepository: Optional<Paiement> findById(Long id)
}
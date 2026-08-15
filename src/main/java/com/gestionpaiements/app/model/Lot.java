package com.gestionpaiements.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "lot")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idLot")
    private Long idLot;

    @Column(name = "nomLot", nullable = false)
    private String nomLot;

    @Column(name = "dateCreation")
    private LocalDate dateCreation;

    // Many lots can be created by one user
    @ManyToOne
    @JoinColumn(name = "idUtilisateur")
    private Utilisateur utilisateur;
}
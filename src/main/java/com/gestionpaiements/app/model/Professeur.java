package com.gestionpaiements.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "professeur")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Professeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProfesseur")
    private Long idProfesseur;

    @Column(name = "cin", nullable = false, unique = true)
    private String cin;

    @Column(name = "ppr", nullable = false)
    private String ppr;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "prenom", nullable = false)
    private String prenom;

    @Column(name = "ddr")
    private LocalDate ddr;

    @Column(name = "grade")
    private String grade;

    @Column(name = "echelle")
    private String echelle;

    @Column(name = "affectation")
    private String affectation;

    @Column(name = "ribBanque")
    private String ribBanque;

    @Column(name = "ribVille")
    private String ribVille;

    @Column(name = "ribNumeroCompte")
    private String ribNumeroCompte;

    @Column(name = "ribCle")
    private String ribCle;
}
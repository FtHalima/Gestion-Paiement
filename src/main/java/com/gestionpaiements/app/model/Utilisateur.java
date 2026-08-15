package com.gestionpaiements.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "utilisateur")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUtilisateur")
    private Long idUtilisateur;

    @Column(name = "nomUtilisateur", nullable = false, unique = true)
    private String nomUtilisateur;

    @Column(name = "motDePasse", nullable = false)
    private String motDePasse;
}
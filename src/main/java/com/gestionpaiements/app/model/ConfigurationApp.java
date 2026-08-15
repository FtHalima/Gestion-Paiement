package com.gestionpaiements.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "configuration_app")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigurationApp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exercice")
    private Integer exercice; // e.g., 2025

    @Column(name = "code_cgnc")
    private String codeCgnc;

    @Column(name = "article")
    private String article;

    @Column(name = "par")
    private String par;

    @Column(name = "lig")
    private String lig;

    @Column(name = "ville_signature")
    private String villeSignature;

    @Column(name = "texte_decret", length = 2000)
    private String texteDecret;

    @Column(name = "nom_direction")
    private String nomDirection;

    @Column(name = "logo")
    @Lob
    private byte[] logo; // store as BLOB; alternatively store path
}
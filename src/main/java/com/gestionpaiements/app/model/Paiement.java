package com.gestionpaiements.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "paiement")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Paiement {

    public enum TypePaiement {
        VACATAIRE,
        HEURE_SUP,
        DEPLACEMENT;

        /**
         * Retourne le libellé à afficher dans le PDF selon le type de paiement.
         */
        public String getLibelle() {
            return switch (this) {
                case VACATAIRE -> "Indemnités d'Encadrement";
                case HEURE_SUP -> "Heure Supp";
                case DEPLACEMENT -> "Deplacement";
            };
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPaiement")
    private Long idPaiement;

    // Relations
    @ManyToOne
    @JoinColumn(name = "idLot")
    private Lot lot;

    @ManyToOne
    @JoinColumn(name = "idProfesseur")
    private Professeur professeur;

    @ManyToOne
    @JoinColumn(name = "idUtilisateur")
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "typePaiement", nullable = false)
    private TypePaiement typePaiement;

    @Column(name = "objetReglement")
    private String objetReglement;

    @Column(name = "dateDebut")
    private LocalDate dateDebut;

    @Column(name = "dateFin")
    private LocalDate dateFin;

    @Column(name = "nombreHeures")
    private Double nombreHeures;

    @Column(name = "taux")
    private Double taux;

    @Column(name = "tauxIr")
    private Double tauxIr;

    @Column(name = "montantBrut")
    private Double montantBrut;

    @Column(name = "retenueIr")
    private Double retenueIr;

    @Column(name = "montantNet")
    private Double montantNet;

    @Column(name = "modePaiement")
    private String modePaiement;

    @Column(name = "typeReferenceReglement")
    private String typeReferenceReglement;

    @Column(name = "referenceReglement")
    private String referenceReglement;

    @Column(name = "datePaiement")
    private LocalDate datePaiement;

    /**
     * Returns the professor's full name (nom + prenom) for display.
     */
    public String getProfesseurNom() {
        if (professeur == null) {
            return "";
        }
        String nom = professeur.getNom();
        String prenom = professeur.getPrenom();
        return (nom != null ? nom : "") + " " + (prenom != null ? prenom : "");
    }

    /**
     * Returns the libellé of the payment type for display.
     */
    public String getTypePaiementLibelle() {
        return typePaiement != null ? typePaiement.getLibelle() : "";
    }
}
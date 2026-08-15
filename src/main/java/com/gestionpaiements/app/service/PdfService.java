package com.gestionpaiements.app.service;

import com.gestionpaiements.app.dao.ConfigurationRepository;
import com.gestionpaiements.app.model.ConfigurationApp;
import com.gestionpaiements.app.model.Paiement;
import com.gestionpaiements.app.model.Professeur;
import com.gestionpaiements.app.model.Utilisateur;
import com.gestionpaiements.app.util.NumberToFrenchWords;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Service de génération de PDF pour un paiement en utilisant iText 7.
 * Le PDF suit la mise en page décrite dans les spécifications.
 */
@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ConfigurationRepository configRepository;

    public PdfService(ConfigurationRepository configRepository) {
        this.configRepository = configRepository;
    }

    /**
     * Génère un PDF représentant le paiement donné.
     *
     * @param paiement le paiement à mettre en PDF
     * @return tableau d'octets du PDF
     */
    public byte[] genererPdfPaiement(Paiement paiement) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(out);
            // A4 portrait
            Document doc = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer), PageSize.A4);
            doc.setMargins(30, 30, 30, 30);

            // Récupération de la configuration (on suppose une seule ligne)
            ConfigurationApp config = configRepository.findFirstByOrderByIdAsc()
                    .orElseGet(ConfigurationApp::new); // fallback empty config

            // ---------- HEADER ----------
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{20, 80}))
                    .useAllAvailableWidth()
                    .setMarginBottom(10);
            // Logo
            try {
                byte[] logoBytes = config.getLogo();
                Image logoImg;
                if (logoBytes != null && logoBytes.length > 0) {
                    logoImg = new Image(com.itextpdf.io.image.ImageDataFactory.create(logoBytes));
                } else {
                    ClassPathResource logoRes = new ClassPathResource("logo.png");
                    if (logoRes.exists()) {
                        logoImg = new Image(com.itextpdf.io.image.ImageDataFactory.create(logoRes.getInputStream().readAllBytes()));
                    } else {
                        logoImg = null;
                    }
                }
                if (logoImg != null) {
                    logoImg.setWidth(60);
                    Cell logoCell = new Cell().add(logoImg).setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
                    headerTable.addCell(logoCell);
                } else {
                    headerTable.addCell(new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)); // empty
                }
            } catch (IOException e) {
                log.warn("Impossible de charger le logo", e);
                headerTable.addCell(new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER));
            }
            // Text header
            Cell textCell = new Cell();
            Paragraph royaume = new Paragraph("ROYAUME DU MAROC")
                    .setBold()
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER);
            textCell.add(royaume);
            // Ministry name (static, you could make configurable)
            Paragraph ministere = new Paragraph("MINISTERE DE L'EDUCATION NATIONALE")
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER);
            textCell.add(ministere);
            // Direction from config
            if (config.getNomDirection() != null && !config.getNomDirection().isBlank()) {
                Paragraph direction = new Paragraph(config.getNomDirection())
                        .setFontSize(10)
                        .setItalic()
                        .setTextAlignment(TextAlignment.CENTER);
                textCell.add(direction);
            }
            textCell.setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
            headerTable.addCell(textCell);
            doc.add(headerTable);

            // ---------- TITLE ----------
            String titre = "ETAT DES SOMMES DUES POUR FRAIS DE VACATION";
            // Could adapt according to type, but keep as specified
            Paragraph titlePara = new Paragraph(titre)
                    .setBold()
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(12);
            doc.add(titlePara);

            // ---------- CONFIG INFO LINE ----------
            Table infoLine = new Table(UnitValue.createPercentArray(new float[]{20, 20, 20, 20, 20}))
                    .useAllAvailableWidth()
                    .setMarginBottom(6);
            addCell(infoLine, "Exercice :", config.getExercice() != null ? config.getExercice().toString() : "", true);
            addCell(infoLine, "Code CGNC :", config.getCodeCgnc(), false);
            addCell(infoLine, "Article :", config.getArticle(), true);
            addCell(infoLine, "Par :", config.getPar(), false);
            addCell(infoLine, "Lig :", config.getLig(), true);
            doc.add(infoLine);

            // ---------- TEXTE DECRET ----------
            if (config.getTexteDecret() != null && !config.getTexteDecret().isBlank()) {
                Paragraph decreto = new Paragraph(config.getTexteDecret())
                        .setFontSize(8)
                        .setItalic()
                        .setTextAlignment(TextAlignment.JUSTIFIED)
                        .setMarginBottom(8);
                doc.add(decreto);
            }

            // ---------- ENCADRE PROFESSEUR ----------
            Professeur prof = paiement.getProfesseur();
            if (prof != null) {
                Table profBox = new Table(UnitValue.createPercentArray(new float[]{30, 70}))
                        .useAllAvailableWidth()
                        .setMarginBottom(8);
                addCell(profBox, "M. / Mme :", prof.getNom() + " " + prof.getPrenom(), true);
                addCell(profBox, "PPR :", prof.getPpr(), false);
                addCell(profBox, "CIN :", prof.getCin(), true);
                addCell(profBox, "Grade :", prof.getGrade(), false);
                addCell(profBox, "Echelle :", prof.getEchelle(), true);
                addCell(profBox, "DDR :", prof.getDdr() != null ? prof.getDdr().format(DATE_FORMAT) : "", false);
                addCell(profBox, "Affectation :", prof.getAffectation(), true);
                // Give a light background
                profBox.setBackgroundColor(ColorConstants.LIGHT_GRAY, 0.1f);
                doc.add(profBox);
            }

            // ---------- ENCADRE RIB ----------
            if (prof != null) {
                Table ribBox = new Table(UnitValue.createPercentArray(new float[]{30, 70}))
                        .useAllAvailableWidth()
                        .setMarginBottom(8);
                addCell(ribBox, "Banque :", prof.getRibBanque(), true);
                addCell(ribBox, "Ville :", prof.getRibVille(), false);
                addCell(ribBox, "Numéro compte Ribé :", prof.getRibNumeroCompte(), true);
                addCell(ribBox, "Clé :", prof.getRibCle(), false);
                ribBox.setBackgroundColor(ColorConstants.LIGHT_GRAY, 0.1f);
                doc.add(ribBox);
            }

            // ---------- TABLEAU PAIEMENT ----------
            Table paiementTable = new Table(UnitValue.createPercentArray(new float[]{20, 15, 15, 15, 15, 20}))
                    .useAllAvailableWidth()
                    .setMarginBottom(8);
            // Header
            String[] headers = {"Nature des opérations", "Date début", "Date fin", "Heures", "Taux", "Montant Brut"};
            for (String h : headers) {
                Cell cell = new Cell().add(new Paragraph(h).setBold())
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER);
                paiementTable.addCell(cell);
            }
            // Data row
            String nature = paiement.getTypePaiement() != null ? paiement.getTypePaiement().getLibelle() : "";
            addCell(paiementTable, nature, "", false); // nature
            addCell(paiementTable, paiement.getDateDebut() != null ? paiement.getDateDebut().format(DATE_FORMAT) : "", "", false);
            addCell(paiementTable, paiement.getDateFin() != null ? paiement.getDateFin().format(DATE_FORMAT) : "", "", false);
            addCell(paiementTable, paiement.getNombreHeures() != null ? paiement.getNombreHeures().toString() : "", "", false);
            addCell(paiementTable, paiement.getTaux() != null ? paiement.getTaux().toString() : "", "", false);
            addCell(paiementTable, paiement.getMontantBrut() != null ? paiement.getMontantBrut().toString() : "", "", false);
            // Add total row (span first 5 cells, total in last)
            Cell totalLabel = new Cell(1, 5)
                    .add(new Paragraph("TOTAL").setBold())
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.RIGHT);
            Cell totalValue = new Cell()
                    .add(new Paragraph(paiement.getMontantBrut() != null ? paiement.getMontantBrut().toString() : "0"))
                    .setBold()
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.CENTER);
            paiementTable.addCell(totalLabel);
            paiementTable.addCell(totalValue);
            doc.add(paiementTable);

            // ---------- ARRETE A LA SOMME DE ----------
            String enLettres = NumberToFrenchWords.convertirMontantEnLettres(
                    paiement.getMontantNet() != null ? paiement.getMontantNet() : 0.0);
            Paragraph arrete = new Paragraph("Arrêté à la somme de : " + enLettres + " dirhams")
                    .setFontSize(10)
                    .setItalic()
                    .setMarginBottom(8);
            doc.add(arrete);

            // ---------- ZONE SIGNATURES ----------
            Table signatureTable = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                    .setMarginTop(20)
                    .useAllAvailableWidth();
            String ville = config.getVilleSignature() != null ? config.getVilleSignature() : "";
            Cell left = new Cell()
                    .add(new Paragraph("Fait à " + ville + ", le _____________"))
                    .add(new Paragraph("Le Responsable"))
                    .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
            Cell right = new Cell()
                    .add(new Paragraph("Fait à " + ville + ", le _____________"))
                    .add(new Paragraph("L'Intéressé"))
                    .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
            signatureTable.addCell(left);
            signatureTable.addCell(right);
            doc.add(signatureTable);

            // ---------- BAS DE PAGE ----------
            Paragraph basDePage = new Paragraph("Fait à " + ville + ", le _____________   le sous-Ordonnateur")
                    .setFontSize(9)
                    .setItalic()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(10);
            doc.add(basDePage);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF", e);
            return new byte[0];
        }
    }

    private void addCell(Table table, String label, String value, boolean labelBold) {
        Cell labelCell = new Cell().add(new Paragraph(label));
        if (labelBold) {
            labelCell.setBold();
        }
        Cell valueCell = new Cell().add(new Paragraph(value != null ? value : ""));
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}
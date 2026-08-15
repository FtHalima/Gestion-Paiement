package com.gestionpaiements.app.service;

import com.gestionpaiements.app.dao.LotRepository;
import com.gestionpaiements.app.dao.PaiementRepository;
import com.gestionpaiements.app.dao.ProfesseurRepository;
import com.gestionpaiements.app.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

@Service
public class ExcelService {

    private static final Logger log = LoggerFactory.getLogger(ExcelService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PaiementRepository paiementRepository;
    private final ProfesseurRepository professeurRepository;
    private final LotRepository lotRepository;
    private final PaiementService paiementService; // for calculation
    private final ProfesseurService professeurService; // for createOrRecuperer

    public ExcelService(PaiementRepository paiementRepository,
                        ProfesseurRepository professeurRepository,
                        LotRepository lotRepository,
                        PaiementService paiementService,
                        ProfesseurService professeurService) {
        this.paiementRepository = paiementRepository;
        this.professeurRepository = professeurRepository;
        this.lotRepository = lotRepository;
        this.paiementService = paiementService;
        this.professeurService = professeurService;
    }

    // ================== EXPORT ==================

    @Transactional(readOnly = true)
    public byte[] exporterLot(Long idLot) {
        Lot lot = lotRepository.findById(idLot)
                .orElseThrow(() -> new IllegalArgumentException("Lot introuvable avec id: " + idLot));
        List<Paiement> paiements = paiementRepository.findByLot_IdLot(lot.getIdLot());

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Paiements_Lot_" + lot.getIdLot());
            int rowIdx = 0;

            // Header
            Row header = sheet.createRow(rowIdx++);
            String[] headers = {
                    "ID Paiement", "Type Paiement", "Objet Réglement", "Date Début", "Date Fin",
                    "Nb Heures", "Taux", "Taux IR (%)", "Montant Brut", "Retenue IR", "Montant Net",
                    "Mode Paiement", "Type Ref Réglement", "Ref Réglement", "Date Paiement",
                    "Professeur Nom", "Professeur Prénom", "Professeur CIN", "Professeur PPR",
                    "Professeur Grade", "Professeur Affectation", "Professeur RIB Banque",
                    "Professeur RIB Ville", "Professeur RIB N° Compte", "Professeur RIB Clé"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = wb.createCellStyle();
                Font font = wb.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            // Data rows
            for (Paiement p : paiements) {
                Row row = sheet.createRow(rowIdx++);
                int col = 0;
                row.createCell(col++).setCellValue(p.getIdPaiement() != null ? p.getIdPaiement() : -1);
                row.createCell(col++).setCellValue(p.getTypePaiement() != null ? p.getTypePaiement().name() : "");
                row.createCell(col++).setCellValue(p.getObjetReglement() != null ? p.getObjetReglement() : "");
                row.createCell(col++).setCellValue(p.getDateDebut() != null ? p.getDateDebut().format(DATE_FORMAT) : "");
                row.createCell(col++).setCellValue(p.getDateFin() != null ? p.getDateFin().format(DATE_FORMAT) : "");
                row.createCell(col++).setCellValue(p.getNombreHeures() != null ? p.getNombreHeures() : -1);
                row.createCell(col++).setCellValue(p.getTaux() != null ? p.getTaux() : -1);
                row.createCell(col++).setCellValue(p.getTauxIr() != null ? p.getTauxIr() : -1);
                row.createCell(col++).setCellValue(p.getMontantBrut() != null ? p.getMontantBrut() : -1);
                row.createCell(col++).setCellValue(p.getRetenueIr() != null ? p.getRetenueIr() : -1);
                row.createCell(col++).setCellValue(p.getMontantNet() != null ? p.getMontantNet() : -1);
                row.createCell(col++).setCellValue(p.getModePaiement() != null ? p.getModePaiement() : "");
                row.createCell(col++).setCellValue(p.getTypeReferenceReglement() != null ? p.getTypeReferenceReglement() : "");
                row.createCell(col++).setCellValue(p.getReferenceReglement() != null ? p.getReferenceReglement() : "");
                row.createCell(col++).setCellValue(p.getDatePaiement() != null ? p.getDatePaiement().format(DATE_FORMAT) : "");

                Professeur prof = p.getProfesseur();
                if (prof != null) {
                    row.createCell(col++).setCellValue(prof.getNom() != null ? prof.getNom() : "");
                    row.createCell(col++).setCellValue(prof.getPrenom() != null ? prof.getPrenom() : "");
                    row.createCell(col++).setCellValue(prof.getCin() != null ? prof.getCin() : "");
                    row.createCell(col++).setCellValue(prof.getPpr() != null ? prof.getPpr() : "");
                    row.createCell(col++).setCellValue(prof.getGrade() != null ? prof.getGrade() : "");
                    row.createCell(col++).setCellValue(prof.getAffectation() != null ? prof.getAffectation() : "");
                    row.createCell(col++).setCellValue(prof.getRibBanque() != null ? prof.getRibBanque() : "");
                    row.createCell(col++).setCellValue(prof.getRibVille() != null ? prof.getRibVille() : "");
                    row.createCell(col++).setCellValue(prof.getRibNumeroCompte() != null ? prof.getRibNumeroCompte() : "");
                    row.createCell(col++).setCellValue(prof.getRibCle() != null ? prof.getRibCle() : "");
                } else {
                    // fill empty cells for professor columns (10 columns)
                    for (int i = 0; i < 10; i++) {
                        row.createCell(col++).setCellValue("");
                    }
                }
            }

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Erreur lors de l'export Excel du lot {}", idLot, e);
            return new byte[0];
        }
    }

    @Transactional(readOnly = true)
    public byte[] exporterTout() {
        List<Paiement> paiements = paiementRepository.findAllOrderByDatePaiementDesc();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Tous_Paiements");
            int rowIdx = 0;

            // Header (same as exporterLot but without lot-specific columns)
            Row header = sheet.createRow(rowIdx++);
            String[] headers = {
                    "ID Paiement", "Type Paiement", "Objet Réglement", "Date Début", "Date Fin",
                    "Nb Heures", "Taux", "Taux IR (%)", "Montant Brut", "Retenue IR", "Montant Net",
                    "Mode Paiement", "Type Ref Réglement", "Ref Réglement", "Date Paiement",
                    "Professeur Nom", "Professeur Prénom", "Professeur CIN", "Professeur PPR",
                    "Professeur Grade", "Professeur Affectation", "Professeur RIB Banque",
                    "Professeur RIB Ville", "Professeur RIB N° Compte", "Professeur RIB Clé"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = wb.createCellStyle();
                Font font = wb.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            // Data rows
            for (Paiement p : paiements) {
                Row row = sheet.createRow(rowIdx++);
                int col = 0;
                row.createCell(col++).setCellValue(p.getIdPaiement() != null ? p.getIdPaiement() : -1);
                row.createCell(col++).setCellValue(p.getTypePaiement() != null ? p.getTypePaiement().name() : "");
                row.createCell(col++).setCellValue(p.getObjetReglement() != null ? p.getObjetReglement() : "");
                row.createCell(col++).setCellValue(p.getDateDebut() != null ? p.getDateDebut().format(DATE_FORMAT) : "");
                row.createCell(col++).setCellValue(p.getDateFin() != null ? p.getDateFin().format(DATE_FORMAT) : "");
                row.createCell(col++).setCellValue(p.getNombreHeures() != null ? p.getNombreHeures() : -1);
                row.createCell(col++).setCellValue(p.getTaux() != null ? p.getTaux() : -1);
                row.createCell(col++).setCellValue(p.getTauxIr() != null ? p.getTauxIr() : -1);
                row.createCell(col++).setCellValue(p.getMontantBrut() != null ? p.getMontantBrut() : -1);
                row.createCell(col++).setCellValue(p.getRetenueIr() != null ? p.getRetenueIr() : -1);
                row.createCell(col++).setCellValue(p.getMontantNet() != null ? p.getMontantNet() : -1);
                row.createCell(col++).setCellValue(p.getModePaiement() != null ? p.getModePaiement() : "");
                row.createCell(col++).setCellValue(p.getTypeReferenceReglement() != null ? p.getTypeReferenceReglement() : "");
                row.createCell(col++).setCellValue(p.getReferenceReglement() != null ? p.getReferenceReglement() : "");
                row.createCell(col++).setCellValue(p.getDatePaiement() != null ? p.getDatePaiement().format(DATE_FORMAT) : "");

                Professeur prof = p.getProfesseur();
                if (prof != null) {
                    row.createCell(col++).setCellValue(prof.getNom() != null ? prof.getNom() : "");
                    row.createCell(col++).setCellValue(prof.getPrenom() != null ? prof.getPrenom() : "");
                    row.createCell(col++).setCellValue(prof.getCin() != null ? prof.getCin() : "");
                    row.createCell(col++).setCellValue(prof.getPpr() != null ? prof.getPpr() : "");
                    row.createCell(col++).setCellValue(prof.getGrade() != null ? prof.getGrade() : "");
                    row.createCell(col++).setCellValue(prof.getAffectation() != null ? prof.getAffectation() : "");
                    row.createCell(col++).setCellValue(prof.getRibBanque() != null ? prof.getRibBanque() : "");
                    row.createCell(col++).setCellValue(prof.getRibVille() != null ? prof.getRibVille() : "");
                    row.createCell(col++).setCellValue(prof.getRibNumeroCompte() != null ? prof.getRibNumeroCompte() : "");
                    row.createCell(col++).setCellValue(prof.getRibCle() != null ? prof.getRibCle() : "");
                } else {
                    for (int i = 0; i < 10; i++) {
                        row.createCell(col++).setCellValue("");
                    }
                }
            }

            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Erreur lors de l'export Excel global", e);
            return new byte[0];
        }
    }

    // ================== IMPORT PROFESSEURS ==================

    /**
     * Importe une liste de professeurs depuis un fichier Excel.
     * Colonnes attendues (dans cet ordre) :
     * 0 CIN, 1 PPR, 2 Nom, 3 Prénom, 4 Grade, 5 Échelle, 6 Affectation,
     * 7 RibBanque, 8 RibVille, 9 RibNumeroCompte, 10 RibCle
     *
     * @param fichier Excel à lire
     * @return Liste des professeurs créés ou mis à jour
     */
    @Transactional
    public java.util.List<Professeur> importerProfesseurs(File fichier) {
        java.util.List<Professeur> result = new java.util.ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(fichier)) {
            Sheet sheet = wb.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            // Skip header if present (assuming first row is header)
            boolean firstRow = true;
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (firstRow) {
                    firstRow = false;
                    continue; // skip header
                }
                Professeur prof = new Professeur();
                int col = 0;
                prof.setCin(getStringCellValue(row.getCell(col++)));
                prof.setPpr(getStringCellValue(row.getCell(col++)));
                prof.setNom(getStringCellValue(row.getCell(col++)));
                prof.setPrenom(getStringCellValue(row.getCell(col++)));
                prof.setGrade(getStringCellValue(row.getCell(col++)));
                prof.setEchelle(getStringCellValue(row.getCell(col++)));
                prof.setAffectation(getStringCellValue(row.getCell(col++)));
                prof.setRibBanque(getStringCellValue(row.getCell(col++)));
                prof.setRibVille(getStringCellValue(row.getCell(col++)));
                prof.setRibNumeroCompte(getStringCellValue(row.getCell(col++)));
                prof.setRibCle(getStringCellValue(row.getCell(col++)));

                // Use service to create or retrieve
                Professeur saved = professeurService.creerOuRecuperer(prof);
                result.add(saved);
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'import des professeurs depuis {}", fichier.getAbsolutePath(), e);
        }
        return result;
    }

    // ================== IMPORT PAIEMENTS COMPLETS ==================

    /**
     * Importe des paiements depuis un fichier Excel où chaque ligne contient déjà les valeurs
     * nécessaires au calcul. Colonnes attendues (dans cet ordre) :
     * 0 ID Lot, 1 CIN Professeur, 2 PPR Professeur, 3 TypePaiement (VACATAIRE/HEURE_SUP/DEPLACEMENT),
     * 4 ObjetReglement, 5 DateDébut (yyyy-MM-dd), 6 DateFin (yyyy-MM-dd), 7 NombreHeures,
     * 8 Taux, 9 TauxIR (%), 10 ModePaiement, 11 TypeReferenceReglement, 12 ReferenceReglement,
     * 13 DatePaiement (yyyy-MM-dd)
     *
     * Le service calcule les montants et enregistre chaque paiement.
     *
     * @param fichier Excel à lire
     * @return Liste des paiements créés
     */
    @Transactional
    public java.util.List<Paiement> importerPaiementsComplets(File fichier) {
        java.util.List<Paiement> result = new java.util.ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(fichier)) {
            Sheet sheet = wb.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            boolean firstRow = true;
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (firstRow) {
                    firstRow = false;
                    continue;
                }
                Paiement p = new Paiement();
                int col = 0;
                // ID Lot
                Long idLot = getLongCellValue(row.getCell(col++));
                Lot lot = lotRepository.findById(idLot)
                        .orElseThrow(() -> new IllegalArgumentException("Lot introuvable idLot=" + idLot));
                p.setLot(lot);

                // CIN + PPR to find professeur
                String cin = getStringCellValue(row.getCell(col++));
                String ppr = getStringCellValue(row.getCell(col++));
                Professeur prof = professeurRepository.findByCinAndPpr(cin, ppr)
                        .orElseThrow(() -> new IllegalArgumentException("Professeur introuvable CIN=" + cin + " PPR=" + ppr));
                p.setProfesseur(prof);

                // TypePaiement
                String typeStr = getStringCellValue(row.getCell(col++));
                try {
                    p.setTypePaiement(Paiement.TypePaiement.valueOf(typeStr));
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("TypePaiement invalide : " + typeStr, ex);
                }

                p.setObjetReglement(getStringCellValue(row.getCell(col++)));

                // Dates
                p.setDateDebut(parseDate(getStringCellValue(row.getCell(col++))));
                p.setDateFin(parseDate(getStringCellValue(row.getCell(col++))));

                // NombreHeures
                p.setNombreHeures(getDoubleCellValue(row.getCell(col++)));

                // Taux
                p.setTaux(getDoubleCellValue(row.getCell(col++)));

                // TauxIR
                p.setTauxIr(getDoubleCellValue(row.getCell(col++)));

                p.setModePaiement(getStringCellValue(row.getCell(col++)));
                p.setTypeReferenceReglement(getStringCellValue(row.getCell(col++)));
                p.setReferenceReglement(getStringCellValue(row.getCell(col++)));
                p.setDatePaiement(parseDate(getStringCellValue(row.getCell(col++))));

                // idUtilisateur: we could take from lot's utilisateur
                p.setUtilisateur(lot.getUtilisateur());

                // Calculate and save via service
                Paiement saved = paiementService.calculerEtEnregistrer(p);
                result.add(saved);
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'import des paiements depuis {}", fichier.getAbsolutePath(), e);
        }
        return result;
    }

    // ================== HELPERS ==================

    private String getStringCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (IllegalStateException e) {
                    return String.valueOf(cell.getStringCellValue());
                }
            default: return "";
        }
    }

    private Long getLongCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return (long) cell.getNumericCellValue();
        }
        String s = getStringCellValue(cell);
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double getDoubleCellValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        String s = getStringCellValue(cell);
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDate.parse(dateStr, DATE_FORMAT);
        } catch (Exception e) {
            // Try alternative format dd/MM/yyyy
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
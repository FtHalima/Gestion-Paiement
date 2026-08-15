package com.gestionpaiements.app.controller;

import com.gestionpaiements.app.model.Paiement;
import com.gestionpaiements.app.dao.PaiementRepository;
import com.gestionpaiements.app.service.PdfService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/paiement")
public class PaiementPdfController {

    private final PaiementRepository paiementRepository;
    private final PdfService pdfService;

    public PaiementPdfController(PaiementRepository paiementRepository, PdfService pdfService) {
        this.paiementRepository = paiementRepository;
        this.pdfService = pdfService;
    }

    /**
     * Retourne le PDF du paiement identifié par son id.
     * Exemple d'appel : GET /paiement/42/pdf
     */
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<ByteArrayResource> getPdf(@PathVariable Long id) {
        Optional<Paiement> opt = paiementRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Paiement paiement = opt.get();
        byte[] pdfBytes = pdfService.genererPdfPaiement(paiement);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        // Optional: set a filename
        String filename = "paiement_" + paiement.getIdPaiement() + ".pdf";
        headers.setContentDisposition(ContentDisposition.inline().filename(filename).build());
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        ByteArrayResource resource = new ByteArrayResource(pdfBytes);
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(pdfBytes.length)
                .body(resource);
    }
}
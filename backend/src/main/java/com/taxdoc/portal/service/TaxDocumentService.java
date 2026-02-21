package com.taxdoc.portal.service;

import com.taxdoc.portal.exception.ResourceNotFoundException;
import com.taxdoc.portal.model.TaxDocument;
import com.taxdoc.portal.repository.TaxDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class TaxDocumentService {

    private final TaxDocumentRepository documentRepository;
    private final PdfExtractionService pdfExtractionService;

    public TaxDocumentService(TaxDocumentRepository documentRepository, PdfExtractionService pdfExtractionService) {
        this.documentRepository = documentRepository;
        this.pdfExtractionService = pdfExtractionService;
    }

    public TaxDocument uploadAndExtract(String clientId, MultipartFile file) {
        PdfExtractionService.ExtractionResult result = pdfExtractionService.extractFromPdf(file);

        TaxDocument doc = new TaxDocument();
        doc.setClientId(clientId);
        doc.setFileName(file.getOriginalFilename());
        doc.setDocumentType(result.documentType());
        doc.setExtractionStatus(result.status());
        doc.setExtractedFields(result.extractedFields());
        doc.setUploadedAt(Instant.now());

        return documentRepository.save(doc);
    }

    public List<TaxDocument> getDocumentsByClient(String clientId) {
        return documentRepository.findByClientId(clientId);
    }

    public TaxDocument getDocument(String id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
    }

    public TaxDocument reviewDocument(String id, String reviewNotes, String reviewedBy) {
        TaxDocument doc = getDocument(id);
        doc.setExtractionStatus("REVIEWED");
        doc.setReviewNotes(reviewNotes);
        doc.setReviewedBy(reviewedBy);
        doc.setReviewedAt(Instant.now());
        return documentRepository.save(doc);
    }

    public void deleteDocument(String id) {
        getDocument(id); // verify exists
        documentRepository.deleteById(id);
    }

    public List<Map<String, Object>> countByDocumentType() {
        return documentRepository.countByDocumentType();
    }

    public List<Map<String, Object>> countByExtractionStatus() {
        return documentRepository.countByExtractionStatus();
    }
}

package com.taxdoc.portal.controller;

import com.taxdoc.portal.model.TaxDocument;
import com.taxdoc.portal.service.TaxDocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocumentController {

    private final TaxDocumentService documentService;

    public DocumentController(TaxDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/clients/{clientId}/documents/upload")
    public ResponseEntity<TaxDocument> uploadDocument(
            @PathVariable String clientId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadAndExtract(clientId, file));
    }

    @GetMapping("/clients/{clientId}/documents")
    public ResponseEntity<List<TaxDocument>> getClientDocuments(@PathVariable String clientId) {
        return ResponseEntity.ok(documentService.getDocumentsByClient(clientId));
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<TaxDocument> getDocument(@PathVariable String id) {
        return ResponseEntity.ok(documentService.getDocument(id));
    }

    @PutMapping("/documents/{id}/review")
    public ResponseEntity<TaxDocument> reviewDocument(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        String reviewNotes = body.getOrDefault("reviewNotes", "");
        String reviewedBy = body.getOrDefault("reviewedBy", "Preparer");
        return ResponseEntity.ok(documentService.reviewDocument(id, reviewNotes, reviewedBy));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable String id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}

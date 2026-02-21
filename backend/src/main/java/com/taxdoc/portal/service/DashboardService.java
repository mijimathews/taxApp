package com.taxdoc.portal.service;

import com.taxdoc.portal.repository.ClientRepository;
import com.taxdoc.portal.repository.TaxDocumentRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ClientRepository clientRepository;
    private final TaxDocumentRepository documentRepository;

    public DashboardService(ClientRepository clientRepository, TaxDocumentRepository documentRepository) {
        this.clientRepository = clientRepository;
        this.documentRepository = documentRepository;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalClients = clientRepository.count();
        stats.put("totalClients", totalClients);

        List<Map<String, Object>> docsByType = documentRepository.countByDocumentType();
        stats.put("documentsByType", docsByType);

        List<Map<String, Object>> docsByStatus = documentRepository.countByExtractionStatus();
        stats.put("documentsByStatus", docsByStatus);

        long totalDocuments = docsByType.stream()
                .mapToLong(m -> ((Number) m.getOrDefault("count", 0)).longValue())
                .sum();
        stats.put("totalDocuments", totalDocuments);

        long pendingReview = clientRepository.findByStatus("IN_REVIEW").size();
        stats.put("pendingReview", pendingReview);

        long completed = clientRepository.findByStatus("COMPLETE").size();
        stats.put("completed", completed);

        return stats;
    }
}

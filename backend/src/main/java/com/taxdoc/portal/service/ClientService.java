package com.taxdoc.portal.service;

import com.taxdoc.portal.exception.ResourceNotFoundException;
import com.taxdoc.portal.model.Client;
import com.taxdoc.portal.model.TaxDocument;
import com.taxdoc.portal.repository.ClientRepository;
import com.taxdoc.portal.repository.TaxDocumentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final TaxDocumentRepository taxDocumentRepository;

    public ClientService(ClientRepository clientRepository, TaxDocumentRepository taxDocumentRepository) {
        this.clientRepository = clientRepository;
        this.taxDocumentRepository = taxDocumentRepository;
    }

    public Client createClient(Client client) {
        client.setStatus("INTAKE");
        client.setCreatedAt(Instant.now());
        client.setUpdatedAt(Instant.now());

        // Mask SSN — store only last 4
        if (client.getSsn() != null && client.getSsn().length() >= 4) {
            String last4 = client.getSsn().replaceAll("[^\\d]", "");
            if (last4.length() >= 4) {
                last4 = last4.substring(last4.length() - 4);
            }
            client.setSsn("XXX-XX-" + last4);
        }

        return clientRepository.save(client);
    }

    public List<Client> getAllClients(String status, Integer taxYear, String search) {
        if (search != null && !search.isBlank()) {
            return clientRepository.searchByNameOrEmail("%" + search + "%");
        }
        if (status != null && taxYear != null) {
            return clientRepository.findByStatusAndTaxYear(status, taxYear);
        }
        if (status != null) {
            return clientRepository.findByStatus(status);
        }
        if (taxYear != null) {
            return clientRepository.findByTaxYear(taxYear);
        }
        return clientRepository.findAll().stream().toList();
    }

    public Client getClient(String id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found: " + id));
    }

    public Client updateClient(String id, Client updates) {
        Client existing = getClient(id);

        if (updates.getFirstName() != null) existing.setFirstName(updates.getFirstName());
        if (updates.getLastName() != null) existing.setLastName(updates.getLastName());
        if (updates.getEmail() != null) existing.setEmail(updates.getEmail());
        if (updates.getPhone() != null) existing.setPhone(updates.getPhone());
        if (updates.getStatus() != null) existing.setStatus(updates.getStatus());
        if (updates.getTaxYear() != 0) existing.setTaxYear(updates.getTaxYear());
        existing.setUpdatedAt(Instant.now());

        return clientRepository.save(existing);
    }

    public void deleteClient(String id) {
        getClient(id); // verify exists
        taxDocumentRepository.deleteByClientId(id);
        clientRepository.deleteById(id);
    }

    public List<TaxDocument> getClientDocuments(String clientId) {
        getClient(clientId); // verify exists
        return taxDocumentRepository.findByClientId(clientId);
    }
}

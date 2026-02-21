package com.taxdoc.portal.controller;

import com.taxdoc.portal.model.Client;
import com.taxdoc.portal.model.TaxDocument;
import com.taxdoc.portal.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.createClient(client));
    }

    @GetMapping
    public ResponseEntity<List<Client>> getAllClients(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer taxYear,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(clientService.getAllClients(status, taxYear, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getClient(@PathVariable String id) {
        Client client = clientService.getClient(id);
        List<TaxDocument> documents = clientService.getClientDocuments(id);

        Map<String, Object> response = new HashMap<>();
        response.put("client", client);
        response.put("documents", documents);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable String id, @RequestBody Client updates) {
        return ResponseEntity.ok(clientService.updateClient(id, updates));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable String id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }
}

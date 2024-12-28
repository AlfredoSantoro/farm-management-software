package com.agricolacertini.rest;

import com.agricolacertini.dto.ClientDto;
import com.agricolacertini.entity.Client;
import com.agricolacertini.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<Client> findAllClients() {
        return this.clientService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> findClientById(@PathVariable("id") Long id) {
        Optional<Client> client = this.clientService.findByIdOptional(id);
        return client
                .map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Void> createClient(@RequestBody ClientDto clientDto) {
        this.clientService.save(clientDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable("id") Long id, @RequestBody ClientDto clientDto) {
        Optional<Client> existingClient = this.clientService.findByIdOptional(id);
        if (existingClient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Client clientUpdated = this.clientService.update(existingClient.get(), clientDto);
        return ResponseEntity.ok(clientUpdated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        Optional<Client> existingClient = this.clientService.findByIdOptional(id);
        if (existingClient.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        this.clientService.delete(existingClient.get());
        return ResponseEntity.noContent().build();
    }
}

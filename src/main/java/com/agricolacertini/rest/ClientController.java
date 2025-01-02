package com.agricolacertini.rest;

import com.agricolacertini.dto.client.CreateClientDto;
import com.agricolacertini.dto.client.UpdateClientDto;
import com.agricolacertini.dto.client.ViewClientDto;
import com.agricolacertini.entity.Client;
import com.agricolacertini.exception.DataNotFound;
import com.agricolacertini.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<ViewClientDto> findAllClients() {
        return this.clientService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> findClientById(@PathVariable("id") Long id) {
        final Client client;
        try {
            client = this.clientService.findById(id);
        } catch (DataNotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(client);
    }

    @PostMapping
    public ResponseEntity<Void> createClient(@RequestBody CreateClientDto createClientDto) {
        this.clientService.save(createClientDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping
    public ResponseEntity<Client> updateClient(@RequestBody UpdateClientDto updateClientDto) {
        final Client clientUpdated;
        try {
            clientUpdated = this.clientService.update(updateClientDto);
        } catch (DataNotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(clientUpdated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        try {
            this.clientService.delete(id);
        } catch (DataNotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.noContent().build();
    }
}

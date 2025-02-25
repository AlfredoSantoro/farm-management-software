package com.agricolacertini.rest;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientEntity;
import com.agricolacertini.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/clients")
public class ClientRestController {

    private final ClientService clientService;

    @Autowired
    public ClientRestController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<Void> createClient(@RequestBody CreateClientDto createClientDto) {
        this.clientService.save(createClientDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        final ResponseEntity<Void> responseEntity;
        final Optional<ClientEntity> clientUpdated = this.clientService.findById(id);
        if (clientUpdated.isPresent()) {
            this.clientService.delete(clientUpdated.get());
            responseEntity = ResponseEntity.status(HttpStatus.OK).build();
        } else {
            responseEntity = ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return responseEntity;
    }

    @GetMapping
    public List<ViewClientDto> findAllClients() {
        return this.clientService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientEntity> findClientById(@PathVariable("id") Long id) {
        final Optional<ClientEntity> clientOptional = this.clientService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<ClientEntity> updateClient(@RequestBody UpdateClientDto updateClientDto) {
        final Optional<ClientEntity> clientUpdated = this.clientService.findById(updateClientDto.getId());
        return clientUpdated.map(client -> ResponseEntity.ok(this.clientService.update(updateClientDto, client))).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

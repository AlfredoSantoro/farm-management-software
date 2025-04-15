package com.agricolacertini.rest;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientiEntity;
import com.agricolacertini.exception.IllegalFiscalCodeException;
import com.agricolacertini.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/clienti")
public class ClientRestController {

    private final ClienteService clienteService;

    @Autowired
    public ClientRestController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<?> creaCliente(@RequestBody CreateClientDto createClientDto) {
        try {
            this.clienteService.save(createClientDto);
        } catch (IllegalFiscalCodeException illegalFiscalCodeException) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Codice fiscale non valido");
        }
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        final ResponseEntity<Void> responseEntity;
        final Optional<ClientiEntity> clientUpdated = this.clienteService.findById(id);
        if (clientUpdated.isPresent()) {
            this.clienteService.delete(clientUpdated.get());
            responseEntity = ResponseEntity.status(HttpStatus.OK).build();
        } else {
            responseEntity = ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return responseEntity;
    }

    @GetMapping
    public List<ViewClientDto> findAllClients() {
        return this.clienteService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientiEntity> findClientById(@PathVariable("id") Long id) {
        final Optional<ClientiEntity> clientOptional = this.clienteService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<ClientiEntity> updateClient(@RequestBody UpdateClientDto updateClientDto) {
        final Optional<ClientiEntity> clientUpdated = this.clienteService.findById(updateClientDto.getId());
        return clientUpdated.map(client -> ResponseEntity.ok(this.clienteService.update(updateClientDto, client))).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

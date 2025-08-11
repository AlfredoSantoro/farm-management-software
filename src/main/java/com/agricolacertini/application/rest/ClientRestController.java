package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.*;
import com.agricolacertini.persistence.entity.ClientEntity;
import com.agricolacertini.business.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/clienti")
public class ClientRestController {

    private final ClientService clientService;
    private final int pageNumber = 0;
    private final int pageSize = 10;

    @Autowired
    public ClientRestController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<?> creaCliente(@RequestBody @Valid CreateDtoClient createClientDto) {
        try {
            this.clientService.save(createClientDto);
        } catch (Exception exception) {
            // something went wrong
            return ResponseEntity.badRequest().body(exception.getMessage());
        }

        // client created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClienteById(@PathVariable("id") Long id) {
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

    @PostMapping("/search")
    public RicercaClientiResponse findClienti(@RequestParam(required = false) Integer pageNumber,
                                                    @RequestParam(required = false) Integer pageSize,
                                                    @RequestBody SearchData searchData) {
        if (Objects.isNull(pageNumber)) {
            pageNumber = this.pageNumber;
        }
        if (Objects.isNull(pageSize)) {
            pageSize = this.pageSize;
        }

        return this.clientService.findAll(PageInfo.builder().pageNumber(pageNumber).pageSize(pageSize).build(), searchData);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientEntity> findClienteById(@PathVariable("id") Long id) {
        final Optional<ClientEntity> clientOptional = this.clientService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<ClientEntity> updateCliente(@RequestBody UpdateDtoClient updateClientDto) {
        final Optional<ClientEntity> clientUpdated = this.clientService.findById(updateClientDto.getId());
        return clientUpdated.map(client -> ResponseEntity.ok(this.clientService.update(updateClientDto, client))).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

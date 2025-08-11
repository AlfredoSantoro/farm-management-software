package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.CreateDtoClient;
import com.agricolacertini.application.model.dto.client.SearchClientResponse;
import com.agricolacertini.application.model.dto.client.SearchData;
import com.agricolacertini.application.model.dto.client.UpdateDtoClient;
import com.agricolacertini.business.exception.CertiniClientNotFoundException;
import com.agricolacertini.business.exception.CertiniInvalidFiscalCodeException;
import com.agricolacertini.business.service.ClientService;
import com.agricolacertini.persistence.entity.ClientEntity;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/clients")
public class ClientRestController {

    private final ClientService clientService;
    private static final int pageNumber = 0;
    private static final int pageSize = 10;

    @Autowired
    public ClientRestController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientEntity> findById(@PathVariable("id") Long id) {
        final Optional<ClientEntity> clientOptional = this.clientService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/search")
    public ResponseEntity<SearchClientResponse> searchClients(@RequestParam(required = false) Integer pageNumber,
                                           @RequestParam(required = false) Integer pageSize,
                                           @RequestBody SearchData searchData) {
        SearchClientResponse body = this.clientService.findAll(PageInfo
                .builder()
                .pageNumber(pageNumber == null ? ClientRestController.pageNumber : pageNumber)
                .pageSize(pageSize == null ? ClientRestController.pageSize : pageSize)
                .build(), searchData);
        return ResponseEntity.ok(body);
    }

    @PostMapping
    public ResponseEntity<ClientEntity> createClient(@RequestBody @Valid CreateDtoClient clientDto) {
        try {
            ClientEntity newClient = this.clientService.save(clientDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(newClient);
        } catch (CertiniInvalidFiscalCodeException certiniInvalidFiscalCodeException) {
            return handleInvalidFiscalCode(certiniInvalidFiscalCodeException);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        try {
            this.clientService.markAsDeleted(id);
            return ResponseEntity.noContent().build();
        } catch (CertiniClientNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping
    public ResponseEntity<ClientEntity> updateClient(@RequestBody UpdateDtoClient clientDto) {
        try {
            this.clientService.updateClient(clientDto);
            return ResponseEntity.ok(this.clientService.updateClient(clientDto));
        } catch (CertiniClientNotFoundException certiniClientNotFoundException) {
            return ResponseEntity.notFound().build();
        }
    }

    private ResponseEntity<ClientEntity> handleInvalidFiscalCode(CertiniInvalidFiscalCodeException e) {
        return ResponseEntity
                .badRequest()
                .header("X-Error-Message", e.getMessage())
                .build();
    }

}

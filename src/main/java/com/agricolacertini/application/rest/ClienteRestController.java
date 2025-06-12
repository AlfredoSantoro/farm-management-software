package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.CreateDtoCliente;
import com.agricolacertini.application.model.dto.client.SearchData;
import com.agricolacertini.application.model.dto.client.UpdateDtoCliente;
import com.agricolacertini.application.model.dto.client.ViewDtoCliente;
import com.agricolacertini.persistence.entity.ClienteEntity;
import com.agricolacertini.business.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/clienti")
public class ClienteRestController {

    private final ClienteService clienteService;
    private final int pageNumber = 0;
    private final int pageSize = 10;

    @Autowired
    public ClienteRestController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<?> creaCliente(@RequestBody @Valid CreateDtoCliente createClientDto) {
        try {
            this.clienteService.save(createClientDto);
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
        final Optional<ClienteEntity> clientUpdated = this.clienteService.findById(id);
        if (clientUpdated.isPresent()) {
            this.clienteService.delete(clientUpdated.get());
            responseEntity = ResponseEntity.status(HttpStatus.OK).build();
        } else {
            responseEntity = ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return responseEntity;
    }

    @PostMapping("/search")
    public List<ViewDtoCliente> findClienti(@RequestParam(required = false) Integer pageNumber,
                                            @RequestParam(required = false) Integer pageSize,
                                            @RequestBody SearchData searchData) {
        if (Objects.isNull(pageNumber)) {
            pageNumber = this.pageNumber;
        }
        if (Objects.isNull(pageSize)) {
            pageSize = this.pageSize;
        }

        return this.clienteService.findAll(PageInfo.builder().pageNumber(pageNumber).pageSize(pageSize).build(), searchData);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteEntity> findClienteById(@PathVariable("id") Long id) {
        final Optional<ClienteEntity> clientOptional = this.clienteService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<ClienteEntity> updateCliente(@RequestBody UpdateDtoCliente updateClientDto) {
        final Optional<ClienteEntity> clientUpdated = this.clienteService.findById(updateClientDto.getId());
        return clientUpdated.map(client -> ResponseEntity.ok(this.clienteService.update(updateClientDto, client))).orElseGet(() -> ResponseEntity.notFound().build());
    }
}

package com.agricolacertini.application.rest;

import com.agricolacertini.application.model.api.PageInfo;
import com.agricolacertini.application.model.api.clienti.CreateDtoClient;
import com.agricolacertini.application.model.api.clienti.SearchClientResponse;
import com.agricolacertini.application.model.api.clienti.SearchData;
import com.agricolacertini.application.model.api.clienti.UpdateDtoClient;
import com.agricolacertini.business.exception.CertiniClientNotFoundException;
import com.agricolacertini.business.exception.CertiniInvalidFiscalCodeException;
import com.agricolacertini.business.service.ClientService;
import com.agricolacertini.persistence.entity.Cliente;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST controller that provides endpoints for managing client resources.
 * This includes operations such as fetching a client by ID, searching for clients,
 * creating new clients, deleting clients, and updating client details.
 * The controller interacts with the {@link ClientService} to perform business logic.
 */
@RestController
@RequestMapping("/clienti")
public class ClienteRestController extends BaseRestController {

    private final ClientService clientService;

    @Autowired
    public ClienteRestController(ClientService clientService) {
        this.clientService = clientService;
    }

    /**
     * Retrieves a client entity by its unique identifier.
     *
     * @param id the unique identifier of the client to retrieve
     * @return a {@code ResponseEntity} containing the {@code ClientEntity} if found, or a {@code ResponseEntity} with
     *         a status of {@code 404 Not Found} if the client does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> findById(@PathVariable("id") Long id) {
        final Optional<Cliente> clientOptional = this.clientService.findById(id);
        return clientOptional.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Searches clients based on the provided search criteria and pagination information.
     *
     * @param pageNumber the page number for pagination (optional, defaults to a predefined value if null)
     * @param pageSize the page size for pagination (optional, defaults to a predefined value if null)
     * @param searchData the search criteria including fields such as nome, cognome, and indirizzo
     * @return a {@link ResponseEntity} containing a {@link SearchClientResponse} with the list of matched clients
     *         and pagination details
     */
    @PostMapping("/ricerca")
    public ResponseEntity<SearchClientResponse> searchClients(@RequestParam(required = false) Integer pageNumber,
                                           @RequestParam(required = false) Integer pageSize,
                                                              @RequestParam(required = false, defaultValue = "false") boolean isPaginated,
                                           @RequestBody SearchData searchData) {
        SearchClientResponse body;
        if (isPaginated) {
            body = this.clientService.findAll(PageInfo
                    .builder()
                    .pageNumber(this.getPageNumber(pageNumber))
                    .pageSize(this.getPageSize(pageSize))
                    .build(), searchData, true);
        } else {
            body = this.clientService.findAll(null, searchData, false);
        }

        return ResponseEntity.ok(body);
    }

    /**
     * Creates a new client entity based on the provided data transfer object.
     * If the fiscal code is invalid, an error response is returned.
     *
     * @param clientDto the data transfer object containing information to create a client
     * @return a response entity containing the created client entity with HTTP status 201 (Created)
     *         or an error response with HTTP status 400 (Bad Request) if the fiscal code is invalid
     */
    @PostMapping
    public ResponseEntity<Cliente> createClient(@RequestBody @Valid CreateDtoClient clientDto) {
        try {
            Cliente newClient = this.clientService.save(clientDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(newClient);
        } catch (CertiniInvalidFiscalCodeException certiniInvalidFiscalCodeException) {
            return handleInvalidFiscalCode(certiniInvalidFiscalCodeException);
        }
    }

    /**
     * Deletes a client identified by the given ID. If the client does not exist or is already marked
     * as deleted, a 404 Not Found response is returned. Otherwise, the client is successfully marked
     * as deleted, and a 204 No Content response is returned.
     *
     * @param id the unique identifier of the client to be deleted
     * @return a {@code ResponseEntity<Void>} with the HTTP status:
     *         - 204 No Content if the client was successfully deleted.
     *         - 404 Not Found if the client does not exist or is already marked as deleted.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable("id") Long id) {
        try {
            this.clientService.markAsDeleted(id);
            return ResponseEntity.noContent().build();
        } catch (CertiniClientNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Updates an existing client with the provided data transfer object (DTO).
     * If the specified client cannot be found or is marked as deleted, a 404 Not Found response is returned.
     *
     * @param clientDto the data transfer object containing updated client information, including the client identifier
     * @return a {@code ResponseEntity<ClientEntity>} containing the updated client entity if successful,
     * or a 404 Not Found status if the client cannot be found
     */
    @PutMapping
    public ResponseEntity<Cliente> updateClient(@RequestBody UpdateDtoClient clientDto) {
        try {
            this.clientService.updateClient(clientDto);
            return ResponseEntity.ok(this.clientService.updateClient(clientDto));
        } catch (CertiniClientNotFoundException certiniClientNotFoundException) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Handles scenarios where an invalid fiscal code exception occurs by returning a Bad Request
     * response with an appropriate error message in the response header.
     *
     * @param e the exception representing the invalid fiscal code error
     * @return a {@code ResponseEntity} with an HTTP 400 Bad Request status and a header containing
     *         the error message from the exception
     */
    private ResponseEntity<Cliente> handleInvalidFiscalCode(CertiniInvalidFiscalCodeException e) {
        return ResponseEntity
                .badRequest()
                .header("X-Error-Message", e.getMessage())
                .build();
    }

}

package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.PageInfo;
import com.agricolacertini.application.model.api.clienti.CreateDtoClient;
import com.agricolacertini.application.model.api.clienti.SearchClientResponse;
import com.agricolacertini.application.model.api.clienti.SearchData;
import com.agricolacertini.application.model.api.clienti.UpdateDtoClient;
import com.agricolacertini.business.exception.CertiniClientNotFoundException;
import com.agricolacertini.business.exception.CertiniInvalidFiscalCodeException;
import com.agricolacertini.business.mapper.ClienteMapper;
import com.agricolacertini.business.specification.ClientSpecification;
import com.agricolacertini.business.util.FiscalCodeValidator;
import com.agricolacertini.persistence.entity.Cliente;
import com.agricolacertini.persistence.repository.ClienteRepository;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ClientSpecification clientSpecification;
    private static final String CLIENT_NOT_FOUND_MESSAGE = "client with id %d not found";

    /**
     * Marks a client as deleted by setting the eliminato field to true.
     * Throws a CertiniClientNotFoundException if the client with the given ID
     * does not exist or is already marked as deleted.
     *
     * @param userId the ID of the client to be marked as deleted
     * @throws CertiniClientNotFoundException if no client with the specified ID exists or is already deleted
     */
    @Transactional
    public void markAsDeleted(Long userId) throws CertiniClientNotFoundException {
        clienteRepository.findByIdAndEliminatoFalse(userId)
                .map(client -> {
                    client.setEliminato(true);
                    return clienteRepository.save(client);
                })
                .orElseThrow(() -> new CertiniClientNotFoundException(
                        String.format(CLIENT_NOT_FOUND_MESSAGE, userId)
                ));
    }
    /**
     * Finds a non-deleted client entity by its unique identifier.
     *
     * @param id the unique identifier of the client to retrieve
     * @return an {@code Optional} containing the {@code ClientEntity} if found and not marked as deleted,
     *         otherwise an empty {@code Optional}
     */
    @Transactional(readOnly = true)
    public Optional<Cliente> findById(Long id) {
        return this.clienteRepository.findByIdAndEliminatoFalse(id);
    }
    /**
     * Retrieves a paginated and filtered list of clients based on the specified search criteria.
     *
     * @param pageInfo the pagination information containing the page number and page size
     * @param searchData the search criteria containing filtering parameters such as nome, cognome,
     *                   and indirizzo
     * @return a {@link SearchClientResponse} containing the list of matched clients and pagination information
     */
    @Transactional(readOnly = true)
    public SearchClientResponse findAll(PageInfo pageInfo, SearchData searchData, boolean isPaginated) {

        if (isPaginated) {
            Page<Cliente> page = this.clienteRepository
                    .findAll(this.clientSpecification.getNomeCognomeIndirizzoLikeSpecs(searchData),
                            PageRequest.of(pageInfo.getPageNumber(), pageInfo.getPageSize()));
            PageInfo pageInfoResponse = PageInfo
                    .builder()
                    .totalPages(page.getTotalPages())
                    .totalElements(page.getTotalElements())
                    .pageNumber(page.getPageable().getPageNumber())
                    .pageSize(page.getPageable().getPageSize())
                    .build();
            return SearchClientResponse
                    .builder()
                    .searchClientsDtoList(page
                            .stream()
                            .map(this.clienteMapper::clientToSearchClientsDto)
                            .toList())
                    .pageInfo(pageInfoResponse).build();
        } else {
            return SearchClientResponse
                    .builder()
                    .searchClientsDtoList(this.clienteRepository
                            .findAll(this.clientSpecification.getNomeCognomeIndirizzoLikeSpecs(searchData))
                            .stream()
                            .map(this.clienteMapper::clientToSearchClientsDto)
                            .toList())
                    .build();
        }

    }

    /**
     * Saves a new client to the database.
     *
     * @param clientDto the client data transfer object containing client information
     * @return the saved client entity
     * @throws CertiniInvalidFiscalCodeException if the fiscal code format is invalid
     * @throws IllegalArgumentException          if the client DTO is null
     */
    @Transactional
    public Cliente save(CreateDtoClient clientDto) throws CertiniInvalidFiscalCodeException {
        validateInput(clientDto);
        validateFiscalCode(clientDto.getCodiceFiscale());

        Cliente cliente = clienteMapper.clientDtoToClientEntity(clientDto);
        return clienteRepository.save(cliente);
    }
    /**
     * Updates an existing client in the database using the provided data transfer object (DTO).
     * If the client with the provided ID is not found or is marked as deleted, a
     * {@link CertiniClientNotFoundException} will be thrown.
     *
     * @param clientDto the data transfer object containing updated client information, including the client identifier
     * @return the updated {@code ClientEntity} after saving it to the database
     * @throws CertiniClientNotFoundException if no client with the specified ID exists or if the client is marked as deleted
     */
    @Transactional
    public Cliente updateClient(UpdateDtoClient clientDto) throws CertiniClientNotFoundException  {
        return clienteRepository.findByIdAndEliminatoFalse(clientDto.getId())
                .map(clientEntityFromDB -> {
                    Cliente clienteToBeUpdated = clienteMapper.updateClient(clientEntityFromDB, clientDto);
                    return clienteRepository.save(clienteToBeUpdated);
                })
                .orElseThrow(() -> new CertiniClientNotFoundException(
                        String.format(CLIENT_NOT_FOUND_MESSAGE, clientDto.getId())
                ));
    }
    /**
     * Validates the provided client data transfer object.
     *
     * @param clientDto the client data transfer object to validate
     * @throws IllegalArgumentException if the provided client DTO is null
     */
    private void validateInput(CreateDtoClient clientDto) {
        if (clientDto == null) {
            throw new IllegalArgumentException("Client DTO cannot be null");
        }
    }
    /**
     * Validates the provided fiscal code. The fiscal code must not be blank and must adhere to
     * a specific format defined by the {@code FiscalCodeValidator.isValid} method. If the fiscal code
     * is invalid, an exception is thrown.
     *
     * @param fiscalCode the fiscal code to be validated
     * @throws CertiniInvalidFiscalCodeException if the fiscal code is invalid or does not match the expected format
     */
    private void validateFiscalCode(String fiscalCode) throws CertiniInvalidFiscalCodeException {
        if (StringUtils.isNotBlank(fiscalCode) && !FiscalCodeValidator.isValid(fiscalCode)) {
            throw new CertiniInvalidFiscalCodeException("Invalid fiscal code format");
        }
    }
}

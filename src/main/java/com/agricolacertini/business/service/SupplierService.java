package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.PageInfo;
import com.agricolacertini.application.model.api.suppliers.DropdownFornitoreDto;
import com.agricolacertini.application.model.api.suppliers.SupplierDto;
import com.agricolacertini.application.model.api.suppliers.SupplierResponse;
import com.agricolacertini.application.model.api.suppliers.UpdateSupplierDto;
import com.agricolacertini.business.exception.CertiniInvalidCodProvenienzaException;
import com.agricolacertini.business.exception.CertiniSupplierNotFoundException;
import com.agricolacertini.business.mapper.FornitoreMapper;
import com.agricolacertini.persistence.entity.Fornitore;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for handling operations related to suppliers.
 * This class provides methods for finding, creating, updating, and retrieving suppliers
 * with support for pagination and validation of supplier data.
 */
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final FornitoreRepository fornitoreRepository;
    private final FornitoreMapper fornitoreMapper;
    private static final String SUPPLIER_NOT_FOUND_MESSAGE = "supplier with codice provenienza %s not found";

    /**
     * Finds a SupplierEntity by its unique id.
     *
     * @param id of the supplier to be retrieved, must not be null.
     * @return an Optional containing the SupplierEntity if found, or an empty Optional if not found.
     */
    @Transactional(readOnly = true)
    public Optional<Fornitore> findById(Long id) {
        return this.fornitoreRepository.findById(id);
    }

    /**
     * Retrieves a paginated list of supplier entities and relevant paging information.
     *
     * @param pageNumber the page number to retrieve, zero-based index
     * @param pageSize   the number of records to include in a single page
     * @return a {@code SupplierResponse} object containing the list of supplier entities
     *         and page information such as total pages, total elements, page number, and page size
     */
    @Transactional(readOnly = true)
    public SupplierResponse findAll(Integer pageNumber,
                                    Integer pageSize) {
        Page<Fornitore> page = this.fornitoreRepository.findAll(PageRequest.of(pageNumber, pageSize));
        return SupplierResponse
                .builder()
                .supplierEntities(page.toList())
                .pageInfo(PageInfo
                        .builder()
                        .totalPages(page.getTotalPages())
                        .totalElements(page.getTotalElements())
                        .pageNumber(page.getPageable().getPageNumber())
                        .pageSize(page.getPageable().getPageSize())
                        .build())
                .build();
    }

    @Transactional(readOnly = true)
    public List<DropdownFornitoreDto> findAll() {
        return this.fornitoreRepository.findAll().stream()
                .map(fornitoreMapper::supplierEntityToDropdownFornitoreDto)
                .toList();
    }

    /**
     * Creates a new supplier using the provided SupplierDto object.
     * Validates the supplier's codice provenienza before saving the new supplier entity.
     *
     * @param supplierDto the data transfer object containing supplier details
     * @return the created SupplierEntity object after persistence
     * @throws CertiniInvalidCodProvenienzaException if the codice provenienza is invalid
     */
    @Transactional
    public Fornitore createSupplier(SupplierDto supplierDto) throws CertiniInvalidCodProvenienzaException {
        if (!isCodeProvValid()) {
            throw new CertiniInvalidCodProvenienzaException("invalid codice provenienza");
        }
        Fornitore fornitore = fornitoreMapper.supplierDtoToSupplierEntity(supplierDto);
        return this.fornitoreRepository.save(fornitore);
    }

    /**
     * Updates an existing supplier in the system based on the provided SupplierDto.
     * The method retrieves the existing supplier by its codice provenienza (codProv) from the database,
     * updates its details using the provided SupplierDto, and saves the updated supplier.
     * If the supplier with the specified codice provenienza is not found, a CertiniSupplierNotFoundException is thrown.
     *
     * @param updateSupplierDto the data transfer object containing the updated information of the supplier
     * @return the updated SupplierEntity after it is saved in the database
     * @throws CertiniSupplierNotFoundException if a supplier with the specified codice provenienza is not found
     */
    @Transactional
    public Fornitore updateSupplier(UpdateSupplierDto updateSupplierDto) throws CertiniSupplierNotFoundException {
        return this.fornitoreRepository.findById(updateSupplierDto.getId())
                .map(supplierFromDb -> {
                    Fornitore supplierToBeUpdated = fornitoreMapper.updateSupplier(supplierFromDb, updateSupplierDto);
                    return this.fornitoreRepository.save(supplierToBeUpdated);
                })
                .orElseThrow(() -> new CertiniSupplierNotFoundException(
                        String.format(SUPPLIER_NOT_FOUND_MESSAGE, updateSupplierDto.getCodiceProvenienza())
                ));
    }

    protected boolean isCodeProvValid() {
        // TODO
        return true;
    }
}

package com.agricolacertini.business.service;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.*;
import com.agricolacertini.business.specification.ClientSpecification;
import com.agricolacertini.business.util.FiscalCodeValidator;
import com.agricolacertini.persistence.entity.ClientEntity;
import com.agricolacertini.business.mapper.ClientMapper;
import com.agricolacertini.persistence.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final ClientSpecification clientSpecification;

    @Autowired
    public ClientService(ClientRepository clientRepository,
                         ClientMapper clientMapper,
                         ClientSpecification clientSpecification) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.clientSpecification = clientSpecification;
    }

    public void delete(ClientEntity clientEntityFromDB) {
        clientEntityFromDB.setEliminato(true);
        this.clientRepository.save(clientEntityFromDB);
    }

    public Optional<ClientEntity> findById(Long id) {
        return this.getClientIfExists(id);
    }

    public RicercaClientiResponse findAll(PageInfo pageInfo, SearchData searchData) {
        Page<ClientEntity> page = this.clientRepository
                .findAll(this.clientSpecification.getNomeCognomeIndirizzoLikeSpecs(searchData), PageRequest.of(pageInfo.getPageNumber(), pageInfo.getPageSize()));
        PageInfo pageInfoResponse = PageInfo
                .builder()
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageNumber(page.getPageable().getPageNumber())
                .pageSize(page.getPageable().getPageSize())
                .build();
        return RicercaClientiResponse
                .builder()
                .searchClientsDtoList(
                        page
                                .stream()
                                .map(this.clientMapper::clientToSearchClientsDto)
                                .toList())
                .pageInfo(pageInfoResponse)
                .build();
    }

    private Optional<ClientEntity> getClientIfExists(Long clientId) {
        return this.clientRepository
                .findById(clientId);
    }

    public void save(CreateDtoClient createClientDto) throws Exception {
        if (!Objects.isNull(createClientDto.getCodiceFiscale()) && !createClientDto.getCodiceFiscale().isEmpty()) {
            if (!FiscalCodeValidator.isValid(createClientDto.getCodiceFiscale())) {
                throw new Exception("Codice fiscale non valido");
            }
        }
        ClientEntity clientEntity = this.clientMapper.clientDtoToClientEntity(createClientDto);
        this.clientRepository.save(clientEntity);
    }

    public ClientEntity update(UpdateDtoClient updateClientDto, ClientEntity clientEntityFromDB) {
        ClientEntity clientEntityToBeUpdated = this.clientMapper.updateClient(clientEntityFromDB, updateClientDto);
        return this.clientRepository.save(clientEntityToBeUpdated);
    }
}

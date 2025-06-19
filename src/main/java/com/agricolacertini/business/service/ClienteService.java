package com.agricolacertini.business.service;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.*;
import com.agricolacertini.business.specification.ClienteSpecification;
import com.agricolacertini.business.util.CodiceFiscaleValidator;
import com.agricolacertini.persistence.entity.ClienteEntity;
import com.agricolacertini.business.mapper.ClienteMapper;
import com.agricolacertini.persistence.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ClienteSpecification clienteSpecification;

    @Autowired
    public ClienteService(ClienteRepository clienteRepository,
                          ClienteMapper clienteMapper,
                          ClienteSpecification clienteSpecification) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.clienteSpecification = clienteSpecification;
    }

    public void delete(ClienteEntity clienteEntityFromDB) {
        clienteEntityFromDB.setEliminato(true);
        this.clienteRepository.save(clienteEntityFromDB);
    }

    public Optional<ClienteEntity> findById(Long id) {
        return this.getClientIfExists(id);
    }

    public RicercaClientiResponse findAll(PageInfo pageInfo, SearchData searchData) {
        Page<ClienteEntity> page = this.clienteRepository
                .findAll(this.clienteSpecification.getNomeCognomeIndirizzoLikeSpecs(searchData), PageRequest.of(pageInfo.getPageNumber(), pageInfo.getPageSize()));
        PageInfo pageInfoResponse = PageInfo
                .builder()
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageNumber(page.getPageable().getPageNumber())
                .pageSize(page.getPageable().getPageSize())
                .build();
        return RicercaClientiResponse
                .builder()
                .ricercaClientiDtoList(
                        page
                                .stream()
                                .map(this.clienteMapper::clientToRicercaClientiDto)
                                .toList())
                .pageInfo(pageInfoResponse)
                .build();
    }

    private Optional<ClienteEntity> getClientIfExists(Long clientId) {
        return this.clienteRepository
                .findById(clientId);
    }

    public void save(CreateDtoCliente createClientDto) throws Exception {
        if (!Objects.isNull(createClientDto.getCodiceFiscale()) && !createClientDto.getCodiceFiscale().isEmpty()) {
            if (!CodiceFiscaleValidator.isValid(createClientDto.getCodiceFiscale())) {
                throw new Exception("Codice fiscale non valido");
            }
        }
        ClienteEntity clienteEntity = this.clienteMapper.clientDtoToClient(createClientDto);
        this.clienteRepository.save(clienteEntity);
    }

    public ClienteEntity update(UpdateDtoCliente updateClientDto, ClienteEntity clienteEntityFromDB) {
        ClienteEntity clienteEntityToBeUpdated = this.clienteMapper.updateClient(clienteEntityFromDB, updateClientDto);
        return this.clienteRepository.save(clienteEntityToBeUpdated);
    }
}

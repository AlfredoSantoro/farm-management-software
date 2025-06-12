package com.agricolacertini.business.service;

import com.agricolacertini.application.model.PageInfo;
import com.agricolacertini.application.model.dto.client.CreateDtoCliente;
import com.agricolacertini.application.model.dto.client.SearchData;
import com.agricolacertini.application.model.dto.client.UpdateDtoCliente;
import com.agricolacertini.application.model.dto.client.ViewDtoCliente;
import com.agricolacertini.business.specification.ClienteSpecification;
import com.agricolacertini.business.util.CodiceFiscaleValidator;
import com.agricolacertini.persistence.entity.ClienteEntity;
import com.agricolacertini.business.mapper.ClienteMapper;
import com.agricolacertini.persistence.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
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

    public List<ViewDtoCliente> findAll(PageInfo pageInfo, SearchData searchData) {
        return this.clienteRepository
                .findAll(this.clienteSpecification.getNomeCognomeIndirizzoLikeSpecs(searchData),PageRequest.of(pageInfo.getPageNumber(), pageInfo.getPageSize()))
                .stream()
                .filter(this::isNotDeleted)
                .map(this.clienteMapper::clientToViewClientDto)
                .toList();
    }

    private boolean isNotDeleted(ClienteEntity clienteEntity) {
        return clienteEntity.getEliminato() == false;
    }

    private Optional<ClienteEntity> getClientIfExists(Long clientId) {
        return this.clienteRepository
                .findById(clientId);
    }

    public void save(CreateDtoCliente createClientDto) throws Exception {
        if (!createClientDto.getCodiceFiscale().isEmpty()) {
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

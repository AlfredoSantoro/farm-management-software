package com.agricolacertini.service;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientEntity;
import com.agricolacertini.mapper.ClientMapper;
import com.agricolacertini.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Autowired
    public ClientService(ClientRepository clientRepository,
                         ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public void delete(ClientEntity clientEntityFromDB) {
        clientEntityFromDB.setDeleted(true);
        this.clientRepository.save(clientEntityFromDB);
    }

    public Optional<ClientEntity> findById(Long id) {
        return this.getClientIfExists(id);
    }

    public List<ViewClientDto> findAll() {
        return this.clientRepository
                .findAll()
                .stream()
                .filter(it -> !it.getDeleted())
                .map(this.clientMapper::clientToViewClientDto)
                .toList();
    }

    private Optional<ClientEntity> getClientIfExists(Long clientId) {
        return this.clientRepository
                .findById(clientId);
    }

    public void save(CreateClientDto createClientDto) {
        ClientEntity clientEntityCreated = this.clientMapper.clientDtoToClient(createClientDto);
        // TODO check sul fiscal code
        this.clientRepository.save(clientEntityCreated);
    }

    public ClientEntity update(UpdateClientDto updateClientDto, ClientEntity clientEntityFromDB) {
        ClientEntity clientEntityToBeUpdated = this.clientMapper.updateClient(clientEntityFromDB, updateClientDto);
        return this.clientRepository.save(clientEntityToBeUpdated);
    }
}

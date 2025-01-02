package com.agricolacertini.service;

import com.agricolacertini.dto.client.CreateClientDto;
import com.agricolacertini.dto.client.UpdateClientDto;
import com.agricolacertini.dto.client.ViewClientDto;
import com.agricolacertini.entity.Client;
import com.agricolacertini.exception.DataNotFound;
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

    public Client findById(Long id) throws DataNotFound {
        return this.getClientIfExists(id).orElseThrow(() -> new DataNotFound("Client not found"));
    }

    public List<ViewClientDto> findAll() {
        return this.clientRepository
                .findAll()
                .stream()
                .filter(it -> !it.getDeleted())
                .map(this.clientMapper::clientToViewClientDto)
                .toList();
    }

    public void save(CreateClientDto createClientDto) {
        Client clientCreated = this.clientMapper.clientDtoToClient(createClientDto);
        // TODO check sul fiscal code
        this.clientRepository.save(clientCreated);
    }

    public Client update(UpdateClientDto updateClientDto) throws DataNotFound {
        Client clientFromDB = this.getClientIfExists(updateClientDto.getId()).orElseThrow(() -> new DataNotFound("Client not found"));;
        Client clientToBeUpdated = this.clientMapper.updateClient(clientFromDB, updateClientDto);
        return this.clientRepository.save(clientToBeUpdated);
    }

    public void delete(Long clientId) throws DataNotFound {
        Client clientFromDB = this.getClientIfExists(clientId).orElseThrow(() -> new DataNotFound("Client not found"));
        clientFromDB.setDeleted(true);
        this.clientRepository.save(clientFromDB);
    }

    private Optional<Client> getClientIfExists(Long clientId) {
        return this.clientRepository
                .findById(clientId);
    }
}

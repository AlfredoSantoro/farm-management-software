package com.agricolacertini.service;

import com.agricolacertini.dto.ClientDto;
import com.agricolacertini.entity.Client;
import com.agricolacertini.mapper.ClientMapper;
import com.agricolacertini.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Autowired
    public ClientService(ClientRepository clientRepository,
                         ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public Optional<Client> findByIdOptional(Long id) {
        return this.clientRepository.findById(id);
    }

    public List<Client> findAll() {
        return this.clientRepository.findAll();
    }

    public void save(ClientDto clientDto) {
        this.clientRepository.save(this.clientMapper.clientDtoToClient(clientDto));
    }

    public Client update(Client clientToBeUpdated, ClientDto updatedClient) {
        return this.clientMapper.updateClient(clientToBeUpdated, updatedClient);
    }

    public void delete(Client client) {
        client.setDeleted(true);
    }
}

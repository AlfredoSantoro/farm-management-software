package com.agricolacertini.service;

import com.agricolacertini.dto.client.post.CreateClientDto;
import com.agricolacertini.dto.client.put.UpdateClientDto;
import com.agricolacertini.dto.client.get.ViewClientDto;
import com.agricolacertini.entity.ClientiEntity;
import com.agricolacertini.exception.IllegalFiscalCodeException;
import com.agricolacertini.mapper.ClientMapper;
import com.agricolacertini.repository.ClientRepository;
import com.agricolacertini.util.CodiceFiscaleValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClienteService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Autowired
    public ClienteService(ClientRepository clientRepository,
                          ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public void delete(ClientiEntity clientiEntityFromDB) {
        clientiEntityFromDB.setEliminato(true);
        this.clientRepository.save(clientiEntityFromDB);
    }

    public Optional<ClientiEntity> findById(Long id) {
        return this.getClientIfExists(id);
    }

    public List<ViewClientDto> findAll() {
        return this.clientRepository
                .findAll()
                .stream()
                .filter(it -> !it.getEliminato())
                .map(this.clientMapper::clientToViewClientDto)
                .toList();
    }

    private Optional<ClientiEntity> getClientIfExists(Long clientId) {
        return this.clientRepository
                .findById(clientId);
    }

    public void save(CreateClientDto createClientDto) throws IllegalFiscalCodeException {
        ClientiEntity clientiEntity = this.clientMapper.clientDtoToClient(createClientDto);
        if (!clientiEntity.getCodiceFiscale().isEmpty()) {
            if (!CodiceFiscaleValidator.isValid(clientiEntity.getCodiceFiscale()))
                throw new IllegalFiscalCodeException("codice fiscale non valido " + createClientDto.getFiscalCode());
        }
        this.clientRepository.save(clientiEntity);
    }

    public ClientiEntity update(UpdateClientDto updateClientDto, ClientiEntity clientiEntityFromDB) {
        ClientiEntity clientiEntityToBeUpdated = this.clientMapper.updateClient(clientiEntityFromDB, updateClientDto);
        return this.clientRepository.save(clientiEntityToBeUpdated);
    }
}

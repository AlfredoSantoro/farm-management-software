package com.agricolacertini.business.service;

import com.agricolacertini.application.model.dto.AllocamentoDTO;
import com.agricolacertini.business.mapper.AllocamentoMapper;
import com.agricolacertini.persistence.entity.Allocamento;
import com.agricolacertini.persistence.repository.AllocamentoRepository;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AllocamentoService {

    private final AllocamentoRepository allocamentoRepository;
    // Iniettiamo i repository per le validazioni
    private final FornitoreRepository fornitoreRepository;
    private final LocaleRepository localeRepository;
    private final AnimaleRepository animaleRepository;
    private final AllocamentoMapper mapper;

    @Transactional(readOnly = true)
    public List<AllocamentoDTO> findAll() {
        return allocamentoRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AllocamentoDTO findById(Long id) {
        Allocamento allocamento = allocamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Allocamento non trovato con ID: " + id));
        return mapper.toDTO(allocamento);
    }


    @Transactional
    public AllocamentoDTO create(AllocamentoDTO dto) {
        // 1. Validazione preliminare: gli ID esterni devono esistere
        validaEsistenzaRelazioni(dto);

        Allocamento entity = mapper.toEntity(dto);
        entity.setId(null);
        Allocamento saved = allocamentoRepository.save(entity);
        return mapper.toDTO(saved);
    }

    @Transactional
    public AllocamentoDTO update(Long id, AllocamentoDTO dto) {
        if (!allocamentoRepository.existsById(id)) {
            throw new EntityNotFoundException("Impossibile aggiornare. Allocamento non trovato con ID: " + id);
        }

        // 1. Validazione preliminare anche in update
        validaEsistenzaRelazioni(dto);

        Allocamento entityToUpdate = mapper.toEntity(dto);
        entityToUpdate.setId(id);

        Allocamento updated = allocamentoRepository.save(entityToUpdate);
        return mapper.toDTO(updated);
    }

    /**
     * Metodo helper privato per verificare che le FK esistano.
     * Lancia EntityNotFoundException se un ID non è valido.
     */
    private void validaEsistenzaRelazioni(AllocamentoDTO dto) {
        // Controllo Fornitore
        // È molto efficiente. existsById è velocissima e ritorna solo un booleano, senza caricare in memoria tutto l'oggetto (che sarebbe uno spreco di risorse solo per controllarne l'esistenza).
        if (dto.getFornitoreId() != null && !fornitoreRepository.existsById(dto.getFornitoreId())) {
            throw new EntityNotFoundException("Fornitore non trovato con ID: " + dto.getFornitoreId());
        }

        // Controllo Locale
        if (dto.getLocaleId() != null && !localeRepository.existsById(dto.getLocaleId())) {
            throw new EntityNotFoundException("Locale non trovato con ID: " + dto.getLocaleId());
        }

        // Controllo Animale (Razza)
        if (dto.getAnimaleId() != null && !animaleRepository.existsById(dto.getAnimaleId())) {
            throw new EntityNotFoundException("Animale non trovato con ID: " + dto.getAnimaleId());
        }
    }
}

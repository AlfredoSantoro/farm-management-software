package com.agricolacertini.business.service;

import com.agricolacertini.application.model.dto.AllocamentoDTO;
import com.agricolacertini.application.model.dto.LocaleDashboardDTO;
import com.agricolacertini.business.mapper.AllocamentoMapper;
import com.agricolacertini.persistence.entity.Allocamento;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.repository.AllocamentoRepository;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    public List<LocaleDashboardDTO> getDashboardData() {
        // 1. Recuperiamo tutto con una sola query ottimizzata
        List<Allocamento> allEntities = allocamentoRepository.findAllWithAssociations();

        // 2. Raggruppiamo per Locale (Entità Locale intera come chiave)
        Map<Locale, List<Allocamento>> groupedMap = allEntities.stream()
                .collect(Collectors.groupingBy(Allocamento::getLocale));

        // 3. Trasformiamo la Mappa in una Lista di DTO Dashboard
        List<LocaleDashboardDTO> dashboardList = new ArrayList<>();

        groupedMap.forEach((locale, listaAllocazioni) -> {
            // Convertiamo la lista di entità in lista di DTO
            List<AllocamentoDTO> dtos = listaAllocazioni.stream()
                    .map(mapper::toDTO)
                    .collect(Collectors.toList());

            // Calcoliamo il totale per questo locale
            int tot = dtos.stream()
                    .mapToInt(d -> d.getQuantita() != null ? d.getQuantita() : 0)
                    .sum();

            // Creiamo l'oggetto Dashboard
            LocaleDashboardDTO dashboardDTO = new LocaleDashboardDTO(
                    locale.getId(),
                    locale.getNome(),
                    tot,
                    dtos
            );

            dashboardList.add(dashboardDTO);
        });

        dashboardList.sort((a, b) -> a.getNomeLocale().compareToIgnoreCase(b.getNomeLocale()));

        return dashboardList;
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

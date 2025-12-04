package com.agricolacertini.business.service;

import com.agricolacertini.application.model.dto.LottoDTO;
import com.agricolacertini.application.model.dto.LocaleDashboardDTO;
import com.agricolacertini.business.mapper.LottoMapper;
import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.repository.LottoRepository;
import com.agricolacertini.persistence.repository.TipoAnimaleRepository;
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
public class LottoService {

    private final LottoRepository lottoRepository;
    // Iniettiamo i repository per le validazioni
    private final FornitoreRepository fornitoreRepository;
    private final LocaleRepository localeRepository;
    private final TipoAnimaleRepository tipoAnimaleRepository;
    private final LottoMapper mapper;

    @Transactional(readOnly = true)
    public List<LottoDTO> findAll() {
        return lottoRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocaleDashboardDTO> getDashboardData() {
        // 1. Recuperiamo tutto con una sola query ottimizzata
        List<Lotto> allEntities = lottoRepository.findAllWithAssociations();

        // 2. Raggruppiamo per Locale (Entità Locale intera come chiave)
        Map<Locale, List<Lotto>> groupedMap = allEntities.stream()
                .collect(Collectors.groupingBy(Lotto::getLocale));

        // 3. Trasformiamo la Mappa in una Lista di DTO Dashboard
        List<LocaleDashboardDTO> dashboardList = new ArrayList<>();

        groupedMap.forEach((locale, listaAllocazioni) -> {
            // Convertiamo la lista di entità in lista di DTO
            List<LottoDTO> dtos = listaAllocazioni.stream()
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

        dashboardList.sort((a, b) -> a.getLocale().compareToIgnoreCase(b.getLocale()));

        return dashboardList;
    }

    @Transactional(readOnly = true)
    public LottoDTO findById(Long id) {
        Lotto lotto = lottoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Allocamento non trovato con ID: " + id));
        return mapper.toDTO(lotto);
    }


    @Transactional
    public LottoDTO create(LottoDTO dto) {
        // 1. Validazione preliminare: gli ID esterni devono esistere
        validaEsistenzaRelazioni(dto);

        Lotto entity = mapper.toEntity(dto);
        entity.setId(null);
        Lotto saved = lottoRepository.save(entity);
        return mapper.toDTO(saved);
    }

    @Transactional
    public LottoDTO update(Long id, LottoDTO dto) {
        if (!lottoRepository.existsById(id)) {
            throw new EntityNotFoundException("Impossibile aggiornare. Allocamento non trovato con ID: " + id);
        }

        // 1. Validazione preliminare anche in update
        validaEsistenzaRelazioni(dto);

        Lotto entityToUpdate = mapper.toEntity(dto);
        entityToUpdate.setId(id);

        Lotto updated = lottoRepository.save(entityToUpdate);
        return mapper.toDTO(updated);
    }

    /**
     * Metodo helper privato per verificare che le FK esistano.
     * Lancia EntityNotFoundException se un ID non è valido.
     */
    private void validaEsistenzaRelazioni(LottoDTO dto) {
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
        if (dto.getTipoAnimaleId() != null && !tipoAnimaleRepository.existsById(dto.getTipoAnimaleId())) {
            throw new EntityNotFoundException("Animale non trovato con ID: " + dto.getTipoAnimaleId());
        }
    }
}

package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.lotti.*;
import com.agricolacertini.business.mapper.LottoMapper;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import com.agricolacertini.persistence.repository.LottoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LottoService {

    private final LottoRepository lottoRepository;
    // Iniettiamo i repository per le validazioni
    private final FornitoreRepository fornitoreRepository;
    private final LocaleRepository localeRepository;
    private final AnimaleRepository animaleRepository;
    private final LottoMapper mapper;

    @Transactional(readOnly = true)
    public List<LottoDTODashboard> findAll() {
        return lottoRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<Lotto> getById(Long id) {
        return this.lottoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public DashboardLocaliDTO getDashboardData() {

        final DashboardLocaliDTO dashboardLocaliDto = new DashboardLocaliDTO();

        // 1. Recuperiamo tutto con una sola query ottimizzata
        List<Lotto> allEntities = this.lottoRepository.findAllWithAssociations();

        // 2. Raggruppiamo per Locale (Entità Locale intera come chiave)
        Map<Locale, List<Lotto>> groupedMap = allEntities.stream()
                .collect(Collectors.groupingBy(Lotto::getLocale));

        // 3. Trasformiamo la Mappa in una Lista di DTO Dashboard
        List<DettaglioLocale> dettaglioLocali = new ArrayList<>();

        // Calcoliamo i dati per locale
        groupedMap.forEach((locale, lotti) -> {

            // Convertiamo la lista di entità in lista di DTO
            List<LottoDTODashboard> lottoDTODashboards = lotti.stream()
                    .map(this.mapper::toDTO)
                    .collect(Collectors.toList());

            int totaleAnimaliCorrenti = lottoDTODashboards.stream()
                    .mapToInt(d -> d.getQuantitaCorrente() != null ? d.getQuantitaCorrente() : 0)
                    .sum();

            int quantitaInizialeTot = lottoDTODashboards.stream()
                    .mapToInt(d -> d.getQuantitaIniziale() != null ? d.getQuantitaIniziale() : 0)
                    .sum();

            int totaleAnimaliMorti = lottoDTODashboards.stream()
                    .mapToInt(d -> d.getNumeroMorti() != null ? d.getNumeroMorti() : 0)
                    .sum();

            // Creiamo l'oggetto DettaglioLocale
            DettaglioLocale dettaglioLocale = new DettaglioLocale(
                    locale.getId(),
                    locale.getNome(),
                    totaleAnimaliCorrenti,
                    quantitaInizialeTot,
                    lottoDTODashboards
            );

            dashboardLocaliDto.setAnimaliViviTotali(dashboardLocaliDto.getAnimaliViviTotali() + totaleAnimaliCorrenti);
            dashboardLocaliDto.setAnimaliMortiTotali(dashboardLocaliDto.getAnimaliMortiTotali() + totaleAnimaliMorti);
            dashboardLocaliDto.setAnimaliTotali(dashboardLocaliDto.getAnimaliTotali() + quantitaInizialeTot);

            dettaglioLocali.add(dettaglioLocale);
        });

        dettaglioLocali.sort((a, b) -> a.getLocale().compareToIgnoreCase(b.getLocale()));

        dashboardLocaliDto.setDettagliLocali(dettaglioLocali);

        return dashboardLocaliDto;
    }

    @Transactional(readOnly = true)
    public LottoDTODashboard findById(Long id) {
        Optional<Lotto> lotto = this.lottoRepository.findById(id);
        return lotto.map(this.mapper::toDTO).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<LottiLocaleDTO> findLottiByLocale(Long localeId) {
        return this.lottoRepository.findByLocaleIdAndQuantitaCorrenteGreaterThan(localeId, 0)
                .stream()
                .map(this.mapper::toLottiLocaleDTO)
                .toList();
    }

    @Transactional
    public void create(LottoDTOUserInput lottoDTO) {
        // 1. Validazione preliminare: gli ID esterni devono esistere
        validaEsistenzaRelazioni(lottoDTO.getFornitoreId(), lottoDTO.getLocaleId(), lottoDTO.getAnimaleId());

        this.validate(lottoDTO);

        Lotto lottoEntity = this.mapper.toEntity(LottoDtoMapperInput
                .builder()
                        .dataDiNascita(lottoDTO.getDataDiNascita())
                        .quantitaIniziale(lottoDTO.getQuantitaIniziale())
                        .quantitaCorrente(lottoDTO.getQuantitaCorrente() - lottoDTO.getNumeroMorti())
                        .numeroMorti(lottoDTO.getNumeroMorti())
                .dataMorte(lottoDTO.getDataMorte())
                        .prezzoUnitario(lottoDTO.getPrezzoUnitario())
                .build());

        lottoEntity.setId(null);


        // 2. Impostiamo le associazioni usando getReferenceById (che è più efficiente di findById perché non carica l'entità completa in memoria, ma solo un proxy)
        lottoEntity.setFornitore(this.fornitoreRepository.getReferenceById(lottoDTO.getFornitoreId()));
        lottoEntity.setAnimale(this.animaleRepository.getReferenceById(lottoDTO.getAnimaleId()));
        lottoEntity.setLocale(this.localeRepository.getReferenceById(lottoDTO.getLocaleId()));
        this.lottoRepository.save(lottoEntity);
    }

    private void validate(LottoDTOUserInput lottoDTO) {
        validateNotNull(lottoDTO);
        validateNonNegative(lottoDTO);
        validateLogicalConsistency(lottoDTO);
    }
    
    private void validateNotNull(LottoDTOUserInput lottoDTO) {
        if (lottoDTO.getQuantitaIniziale() == null 
                || lottoDTO.getQuantitaCorrente() == null 
                || lottoDTO.getNumeroMorti() == null) {
            throw new IllegalArgumentException("Quantità iniziale, quantità corrente e numero morti devono essere valorizzati");
        }
    }
    
    private void validateNonNegative(LottoDTOUserInput lottoDTO) {
        if (lottoDTO.getQuantitaIniziale() < 0
                || lottoDTO.getQuantitaCorrente() < 0 
                || lottoDTO.getNumeroMorti() < 0) {
            throw new IllegalArgumentException("Quantità iniziale, quantità corrente e numero morti non possono essere negativi");
        }
    }
    
    private void validateLogicalConsistency(LottoDTOUserInput lottoDTO) {
        if (lottoDTO.getQuantitaCorrente() > lottoDTO.getQuantitaIniziale()) {
            throw new IllegalArgumentException("Quantità corrente non può essere maggiore di quantità iniziale");
        }
        
        if (lottoDTO.getNumeroMorti() > lottoDTO.getQuantitaCorrente()) {
            throw new IllegalArgumentException("Numero morti non può essere maggiore di quantità corrente");
        }
    }

    @Transactional
    public void update(Long idLotto, LottoDTOUserUpdate lottoDTOUpdate) {
        if (!this.lottoRepository.existsById(idLotto)) {
            throw new EntityNotFoundException("Impossibile aggiornare. Lotto non trovato #" + idLotto);
        }

        // 1. Validazione preliminare anche in update
        validaEsistenzaRelazioni(lottoDTOUpdate.getFornitoreId(), lottoDTOUpdate.getLocaleId(), lottoDTOUpdate.getAnimaleId());

        // 2. Validazione dei dati di input
        this.validate(this.mapper.toUserInput(lottoDTOUpdate));

        // 3. Recuperiamo l'entità da aggiornare, modifichiamola e salviamo

        Lotto lottoToUpdate = this.lottoRepository.getReferenceById(idLotto);
        lottoToUpdate.setFornitore(this.fornitoreRepository.getReferenceById(lottoDTOUpdate.getFornitoreId()));
        lottoToUpdate.setDataDiNascita(lottoDTOUpdate.getDataDiNascita());
        lottoToUpdate.setQuantitaIniziale(lottoDTOUpdate.getQuantitaIniziale());
        lottoToUpdate.setQuantitaCorrente(lottoDTOUpdate.getQuantitaCorrente() - lottoDTOUpdate.getNumeroMorti());
        lottoToUpdate.setNumeroMorti(lottoDTOUpdate.getNumeroMorti());
        lottoToUpdate.setDataMorte(lottoDTOUpdate.getDataMorte());
        lottoToUpdate.setPrezzoUnitario(lottoDTOUpdate.getPrezzoUnitario());
        lottoToUpdate.setAnimale(this.animaleRepository.getReferenceById(lottoDTOUpdate.getAnimaleId()));
        lottoToUpdate.setLocale(this.localeRepository.getReferenceById(lottoDTOUpdate.getLocaleId()));

        this.lottoRepository.save(lottoToUpdate);
    }

    /**
     * Metodo helper privato per verificare che le FK esistano.
     * Lancia EntityNotFoundException se un ID non è valido.
     */
    private void validaEsistenzaRelazioni(Long fornitoreId, Long localeId, Long animaleId) {
        // Controllo Fornitore
        // È molto efficiente. existsById è velocissima e ritorna solo un booleano, senza caricare in memoria tutto l'oggetto (che sarebbe uno spreco di risorse solo per controllarne l'esistenza).
        if (fornitoreId != null && !this.fornitoreRepository.existsById(fornitoreId)) {
            throw new EntityNotFoundException("Fornitore non trovato #" + fornitoreId);
        }

        // Controllo Locale
        if (localeId != null && !this.localeRepository.existsById(localeId)) {
            throw new EntityNotFoundException("Locale non trovato #" + localeId);
        }

        // Controllo Animale
        if (animaleId != null && !this.animaleRepository.existsById(animaleId)) {
            throw new EntityNotFoundException("Animale non trovato #" + animaleId);
        }
    }

    public void updateAll(List<Lotto> lottiToUpdate) {
        this.lottoRepository.saveAll(lottiToUpdate);
    }
}

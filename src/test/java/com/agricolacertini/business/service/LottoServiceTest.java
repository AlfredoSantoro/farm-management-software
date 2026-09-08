package com.agricolacertini.business.service;

import com.agricolacertini.application.model.api.lotti.LottiLocaleDTO;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserInput;
import com.agricolacertini.application.model.api.lotti.LottoDTOUserUpdate;
import com.agricolacertini.application.model.api.lotti.LottoDtoMapperInput;
import com.agricolacertini.business.mapper.LottoMapper;
import com.agricolacertini.persistence.entity.Lotto;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.FornitoreRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import com.agricolacertini.persistence.repository.LottoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LottoServiceTest {

    @Mock
    private LottoRepository lottoRepository;
    @Mock
    private FornitoreRepository fornitoreRepository;
    @Mock
    private LocaleRepository localeRepository;
    @Mock
    private AnimaleRepository animaleRepository;
    @Mock
    private LottoMapper mapper;

    @InjectMocks
    private LottoService lottoService;

    @Test
    void findLottiByLocale_returnsDtoWithQuantita() {
        Long localeId = 3L;
        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setQuantitaCorrente(37);

        LottiLocaleDTO dto = new LottiLocaleDTO();
        dto.setIdLotto(10L);
        dto.setQuantita(37);

        when(lottoRepository.findByLocaleIdAndQuantitaCorrenteGreaterThan(localeId, 0))
                .thenReturn(List.of(lotto));
        when(mapper.toLottiLocaleDTO(lotto)).thenReturn(dto);

        List<LottiLocaleDTO> result = lottoService.findLottiByLocale(localeId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getQuantita()).isEqualTo(37);
    }

    @Test
    void create_passesDataMorteThroughToMapperInput() {
        LottoDTOUserInput input = new LottoDTOUserInput();
        input.setAnimaleId(1L);
        input.setLocaleId(2L);
        input.setFornitoreId(3L);
        input.setDataDiNascita(LocalDate.of(2024, 1, 1));
        input.setQuantitaIniziale(50);
        input.setQuantitaCorrente(40);
        input.setNumeroMorti(10);
        input.setDataMorte(LocalDate.of(2024, 6, 1));
        input.setPrezzoUnitario(BigDecimal.TEN);

        when(fornitoreRepository.existsById(3L)).thenReturn(true);
        when(localeRepository.existsById(2L)).thenReturn(true);
        when(animaleRepository.existsById(1L)).thenReturn(true);
        when(mapper.toEntity(any(LottoDtoMapperInput.class))).thenReturn(new Lotto());

        lottoService.create(input);

        ArgumentCaptor<LottoDtoMapperInput> captor = ArgumentCaptor.forClass(LottoDtoMapperInput.class);
        verify(mapper).toEntity(captor.capture());
        assertThat(captor.getValue().getDataMorte()).isEqualTo(LocalDate.of(2024, 6, 1));
        assertThat(captor.getValue().getNumeroMorti()).isEqualTo(10);
    }

    @Test
    void update_setsDataMorteOnExistingLotto() {
        Long idLotto = 5L;
        LottoDTOUserUpdate update = new LottoDTOUserUpdate();
        update.setAnimaleId(1L);
        update.setLocaleId(2L);
        update.setFornitoreId(3L);
        update.setDataDiNascita(LocalDate.of(2024, 1, 1));
        update.setQuantitaIniziale(50);
        update.setQuantitaCorrente(40);
        update.setNumeroMorti(10);
        update.setDataMorte(LocalDate.of(2024, 7, 15));
        update.setPrezzoUnitario(BigDecimal.TEN);

        when(lottoRepository.existsById(idLotto)).thenReturn(true);
        when(fornitoreRepository.existsById(3L)).thenReturn(true);
        when(localeRepository.existsById(2L)).thenReturn(true);
        when(animaleRepository.existsById(1L)).thenReturn(true);
        LottoDTOUserInput mappedUserInput = new LottoDTOUserInput();
        mappedUserInput.setQuantitaIniziale(50);
        mappedUserInput.setQuantitaCorrente(40);
        mappedUserInput.setNumeroMorti(10);
        when(mapper.toUserInput(update)).thenReturn(mappedUserInput);

        Lotto existingLotto = new Lotto();
        when(lottoRepository.getReferenceById(idLotto)).thenReturn(existingLotto);

        lottoService.update(idLotto, update);

        assertThat(existingLotto.getDataMorte()).isEqualTo(LocalDate.of(2024, 7, 15));
        assertThat(existingLotto.getNumeroMorti()).isEqualTo(10);
        verify(lottoRepository).save(existingLotto);
    }
}
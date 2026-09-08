package com.agricolacertini.business.mapper;

import com.agricolacertini.application.model.api.lotti.LottiLocaleDTO;
import com.agricolacertini.application.model.api.lotti.LottoDTODashboard;
import com.agricolacertini.application.model.api.lotti.LottoDtoMapperInput;
import com.agricolacertini.persistence.entity.Animale;
import com.agricolacertini.persistence.entity.Fornitore;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.entity.Lotto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LottoMapperTest {

    private LottoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new LottoMapperImpl();
    }

    @Test
    void toLottiLocaleDTO_mapsQuantitaFromQuantitaCorrente() {
        Animale animale = new Animale();
        animale.setId(1L);
        animale.setRazza("Chianina");
        animale.setColore("Bianco");

        Fornitore fornitore = new Fornitore();
        fornitore.setId(2L);
        fornitore.setCodiceProvenienza("IT001");

        Locale locale = new Locale();
        locale.setId(3L);
        locale.setNome("Stalla A");

        Lotto lotto = new Lotto();
        lotto.setId(10L);
        lotto.setAnimale(animale);
        lotto.setFornitore(fornitore);
        lotto.setLocale(locale);
        lotto.setDataDiNascita(LocalDate.of(2024, 1, 1));
        lotto.setPrezzoUnitario(new BigDecimal("100.50"));
        lotto.setQuantitaIniziale(50);
        lotto.setQuantitaCorrente(37);
        lotto.setNumeroMorti(13);

        LottiLocaleDTO dto = mapper.toLottiLocaleDTO(lotto);

        assertThat(dto.getIdLotto()).isEqualTo(10L);
        assertThat(dto.getIdAnimale()).isEqualTo(1L);
        assertThat(dto.getRazza()).isEqualTo("Chianina");
        assertThat(dto.getColore()).isEqualTo("Bianco");
        assertThat(dto.getFornitoreId()).isEqualTo(2L);
        assertThat(dto.getCodiceProvenienza()).isEqualTo("IT001");
        assertThat(dto.getDataDiNascita()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(dto.getPrezzoUnitario()).isEqualTo(new BigDecimal("100.50"));
        assertThat(dto.getQuantita()).isEqualTo(37);
    }

    @Test
    void toDTO_mapsDataMorte() {
        Lotto lotto = new Lotto();
        lotto.setAnimale(new Animale());
        lotto.setFornitore(new Fornitore());
        lotto.setLocale(new Locale());
        lotto.setNumeroMorti(13);
        lotto.setDataMorte(LocalDate.of(2024, 6, 1));

        LottoDTODashboard dto = mapper.toDTO(lotto);

        assertThat(dto.getDataMorte()).isEqualTo(LocalDate.of(2024, 6, 1));
    }

    @Test
    void toEntity_mapsDataMorte() {
        LottoDtoMapperInput input = LottoDtoMapperInput.builder()
                .dataDiNascita(LocalDate.of(2024, 1, 1))
                .quantitaIniziale(50)
                .quantitaCorrente(37)
                .numeroMorti(13)
                .dataMorte(LocalDate.of(2024, 6, 1))
                .prezzoUnitario(new BigDecimal("100.50"))
                .build();

        Lotto entity = mapper.toEntity(input);

        assertThat(entity.getDataMorte()).isEqualTo(LocalDate.of(2024, 6, 1));
    }
}
package com.agricolacertini.business.service;

import com.agricolacertini.persistence.entity.Animale;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoadMockService {

    private final LocaleRepository localeRepository;
    private final AnimaleRepository animaleRepository;

    @Autowired
    public LoadMockService(LocaleRepository localeRepository, AnimaleRepository animaleRepository) {
        this.localeRepository = localeRepository;
        this.animaleRepository = animaleRepository;
    }

    @Transactional
    public void loadMockData() {
        this.createAnimali();
        this.createLocali();
    }

    private void createAnimali() {
        this.animaleRepository.saveAll(List.of(
                new Animale("Razza 1", "Rossa", "Note Razza Rossa"),
                new Animale("Razza 2", "Nera", "Note Razza Nera"),
                new Animale("Razza 2", "Marrone", "Note Razza Marrone"),
                new Animale("Razza 4", "Bianca", "Note Razza Bianca"),
                new Animale("Razza 5", "Grigia", "Note Razza Grigia")
        ));
    }

    private void createLocali() {
        this.localeRepository.saveAll(List.of(
                new Locale("Locale 1"),
                new Locale("Locale 2"),
                new Locale("Locale 3"),
                new Locale("Locale 4"),
                new Locale("Locale 5")
        ));
    }
}

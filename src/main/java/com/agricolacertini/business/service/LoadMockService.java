package com.agricolacertini.business.service;

import com.agricolacertini.persistence.entity.Animale;
import com.agricolacertini.persistence.entity.Cliente;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import com.agricolacertini.persistence.repository.ClienteRepository;
import com.agricolacertini.persistence.repository.LocaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoadMockService {

    private final LocaleRepository localeRepository;
    private final AnimaleRepository animaleRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    public LoadMockService(LocaleRepository localeRepository, AnimaleRepository animaleRepository, ClienteRepository clienteRepository) {
        this.localeRepository = localeRepository;
        this.animaleRepository = animaleRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public void loadMockData() {
        this.createAnimali();
        this.createLocali();
        this.createClienti();
    }

    private void createClienti() {
        this.clienteRepository.saveAll(List.of(
                new Cliente("Mario", "Rossi", "Indirizzo Cliente 1", "1234567890", "0987654321", "ASL12345", "Provincia 1", "Comune 1"),
                new Cliente("Franco", "Lombardo", "Indirizzo Cliente 2", "1234567890", "0987654321", "ASL12345", "Provincia 2", "Comune 2"),
                new Cliente("Francesco", "Campitiello", "Indirizzo Cliente 3", "1234567890", "0987654321", "ASL12345", "Provincia 3", "Comune 3"),
                new Cliente("Marco", "Certini", "Indirizzo Cliente 4", "1234567890", "0987654321", "ASL12345", "Provincia 4", "Comune 4"),
                new Cliente("Alberto", "Sarno", "Indirizzo Cliente 4", "1234567890", "0987654321", "ASL12345", "Provincia 4", "Comune 4")
        ));
    }

    private void createAnimali() {
        this.animaleRepository.saveAll(List.of(
                new Animale("Razza 1", "Rosso", "Note Razza Rossa"),
                new Animale("Razza 2", "Nero", "Note Razza Nera"),
                new Animale("Razza 2", "Marrone", "Note Razza Marrone"),
                new Animale("Razza 4", "Bianco", "Note Razza Bianca"),
                new Animale("Razza 5", "Grigio", "Note Razza Grigia")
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

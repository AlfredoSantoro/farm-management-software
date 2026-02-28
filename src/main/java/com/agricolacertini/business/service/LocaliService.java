package com.agricolacertini.business.service;

import com.agricolacertini.application.model.dto.LocaleDropdownDTO;
import com.agricolacertini.business.mapper.LocaleMapper;
import com.agricolacertini.persistence.entity.Locale;
import com.agricolacertini.persistence.repository.LocaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocaliService {

    private final LocaleRepository localeRepository;
    private final LocaleMapper localeMapper;

    @Autowired
    public LocaliService(LocaleRepository localeRepository, LocaleMapper localeMapper) {
        this.localeRepository = localeRepository;
        this.localeMapper = localeMapper;
    }

    @Transactional(readOnly = true)
    public List<LocaleDropdownDTO> getAll() {
        return localeRepository
                .findAll()
                .stream()
                .map(localeMapper::localeToLocaleDropdownDTO)
                .toList();
    }
}

package com.agricolacertini.business.service;

import com.agricolacertini.application.model.dto.AnimaleDropdownDTO;
import com.agricolacertini.business.mapper.AnimaleMapper;
import com.agricolacertini.persistence.entity.Animale;
import com.agricolacertini.persistence.repository.AnimaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnimaliService {

    private final AnimaleRepository animaleRepository;
    private final AnimaleMapper mapper;

    @Autowired
    public AnimaliService(AnimaleRepository animaleRepository, AnimaleMapper mapper) {
        this.animaleRepository = animaleRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<AnimaleDropdownDTO> getAll() {
        return animaleRepository
                .findAll()
                .stream()
                .map(mapper::animaleToAnimaleDropdownDTO)
                .toList();
    }
}

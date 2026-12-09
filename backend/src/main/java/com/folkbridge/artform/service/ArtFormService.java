package com.folkbridge.artform.service;

import com.folkbridge.artform.dto.ArtFormCreateRequest;
import com.folkbridge.artform.dto.ArtFormDto;
import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Art form administration (read is public; create/update restricted to ADMIN).
 */
@Service
@Transactional(readOnly = true)
public class ArtFormService {

    private static final Logger log = LoggerFactory.getLogger(ArtFormService.class);

    private final ArtFormRepository artFormRepository;

    public ArtFormService(ArtFormRepository artFormRepository) {
        this.artFormRepository = artFormRepository;
    }

    public List<ArtFormDto> getAll() {
        return artFormRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ArtFormDto create(ArtFormCreateRequest request) {
        if (artFormRepository.existsByName(request.name())) {
            throw new com.folkbridge.common.exception.EmailAlreadyExistsException(
                    "Art form already exists: " + request.name());
        }
        ArtForm entity = new ArtForm(request.name(), request.description());
        ArtForm saved = artFormRepository.save(entity);
        log.info("Created art form {}", saved.getId());
        return toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ArtFormDto update(Long id, ArtFormCreateRequest request) {
        ArtForm entity = artFormRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Art form not found: " + id));
        if (!entity.getName().equals(request.name()) && artFormRepository.existsByName(request.name())) {
            throw new com.folkbridge.common.exception.EmailAlreadyExistsException(
                    "Art form already exists: " + request.name());
        }
        entity.setName(request.name());
        entity.setDescription(request.description());
        ArtForm saved = artFormRepository.save(entity);
        log.info("Updated art form {}", saved.getId());
        return toDto(saved);
    }

    private ArtFormDto toDto(ArtForm a) {
        return new ArtFormDto(a.getId(), a.getName(), a.getDescription());
    }
}

package com.folkbridge.performer.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.performer.dto.PerformerDto;
import com.folkbridge.performer.dto.PerformerMeDto;
import com.folkbridge.performer.dto.PerformerUpdateRequest;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Performer profile logic. A user may only read/update their own linked performer profile
 * via the /me endpoints; the public /performers/{id} endpoint exposes a limited view.
 */
@Service
@Transactional(readOnly = true)
public class PerformerService {

    private static final Logger log = LoggerFactory.getLogger(PerformerService.class);

    private final PerformerRepository performerRepository;
    private final ArtFormRepository artFormRepository;

    public PerformerService(PerformerRepository performerRepository, ArtFormRepository artFormRepository) {
        this.performerRepository = performerRepository;
        this.artFormRepository = artFormRepository;
    }

    public PerformerDto getPerformer(Long id, boolean includePhone) {
        Performer p = performerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Performer not found: " + id));
        return toDto(p, includePhone);
    }

    public PerformerMeDto getMe(UserPrincipal currentUser) {
        Performer p = performerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Performer profile not found for user " + currentUser.getId()));
        return toMeDto(p);
    }

    @Transactional
    public PerformerMeDto updateMe(UserPrincipal currentUser, PerformerUpdateRequest request) {
        Performer p = performerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Performer profile not found for user " + currentUser.getId()));

        p.setDisplayName(request.displayName());
        p.setType(Performer.Type.valueOf(request.type()));
        p.setGroupSize(request.groupSize());
        p.setExperienceYears(request.experienceYears());
        p.setDistrict(request.district());
        p.setLatitude(request.latitude());
        p.setLongitude(request.longitude());
        p.setBio(request.bio());
        p.setPhone(request.phone());
        p.setProfileImageUrl(request.profileImageUrl());

        Set<ArtForm> artForms = request.artFormIds().stream()
                .map(id -> artFormRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Art form not found: " + id)))
                .collect(Collectors.toSet());
        p.setArtForms(artForms);

        Performer saved = performerRepository.save(p);
        log.info("Updated performer profile {}", saved.getId());
        return toMeDto(saved);
    }

    private PerformerDto toDto(Performer p, boolean includePhone) {
        return new PerformerDto(
                p.getId(), p.getDisplayName(), p.getType().name(),
                p.getGroupSize(), p.getExperienceYears(), p.getDistrict(),
                p.getLatitude(), p.getLongitude(),
                artFormNames(p), p.getBio(), p.getProfileImageUrl(), p.isActive(),
                includePhone ? p.getPhone() : null);
    }

    private PerformerMeDto toMeDto(Performer p) {
        return new PerformerMeDto(
                p.getId(), p.getUser().getId(), p.getUser().getEmail(), p.getUser().getRole().name(),
                p.getDisplayName(), p.getType().name(), p.getGroupSize(), p.getExperienceYears(),
                p.getDistrict(), p.getLatitude(), p.getLongitude(),
                artFormNames(p), p.getBio(), p.getPhone(), p.getProfileImageUrl(), p.isActive());
    }

    private List<String> artFormNames(Performer p) {
        return p.getArtForms().stream()
                .map(ArtForm::getName)
                .sorted()
                .collect(Collectors.toList());
    }
}

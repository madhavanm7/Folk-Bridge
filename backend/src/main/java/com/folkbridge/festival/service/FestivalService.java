package com.folkbridge.festival.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.festival.dto.FestivalDto;
import com.folkbridge.festival.dto.FestivalCreateRequest;
import com.folkbridge.festival.entity.Festival;
import com.folkbridge.festival.repository.FestivalRepository;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Festival lifecycle. Organizers can create/list festivals; only the owning organizer may
 * update or delete their own festivals.
 */
@Service
@Transactional(readOnly = true)
public class FestivalService {

    private static final Logger log = LoggerFactory.getLogger(FestivalService.class);

    private final FestivalRepository festivalRepository;
    private final OrganizerRepository organizerRepository;
    private final ArtFormRepository artFormRepository;

    public FestivalService(FestivalRepository festivalRepository,
                           OrganizerRepository organizerRepository,
                           ArtFormRepository artFormRepository) {
        this.festivalRepository = festivalRepository;
        this.organizerRepository = organizerRepository;
        this.artFormRepository = artFormRepository;
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @Transactional
    public FestivalDto create(UserPrincipal currentUser, FestivalCreateRequest request) {
        Organizer organizer = organizerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer profile not found for user " + currentUser.getId()));

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }

        Set<ArtForm> artForms = request.artFormIds().stream()
                .map(id -> artFormRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Art form not found: " + id)))
                .collect(Collectors.toSet());

        Festival festival = new Festival(
                organizer, request.name(), request.description(), request.district(),
                request.latitude(), request.longitude(), request.startDate(), request.endDate());
        festival.setArtForms(artForms);
        Festival saved = festivalRepository.save(festival);
        log.info("Created festival {} by organizer {}", saved.getId(), organizer.getId());
        return toDto(saved);
    }

    public Page<FestivalDto> getAll(int page, int size) {
        Page<Festival> pageResult = festivalRepository.findAll(
                PageRequest.of(page, size, Sort.by("startDate").ascending()));
        return pageResult.map(this::toDto);
    }

    public FestivalDto getById(Long id) {
        Festival f = festivalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Festival not found: " + id));
        return toDto(f);
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @Transactional
    public FestivalDto update(Long id, UserPrincipal currentUser, FestivalCreateRequest request) {
        Festival f = festivalRepository.findByIdAndOrganizerId(id, currentOrganizerId(currentUser))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Festival not found or not owned by you: " + id));
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        f.setName(request.name());
        f.setDescription(request.description());
        f.setDistrict(request.district());
        f.setLatitude(request.latitude());
        f.setLongitude(request.longitude());
        f.setStartDate(request.startDate());
        f.setEndDate(request.endDate());
        Set<ArtForm> artForms = request.artFormIds().stream()
                .map(artId -> artFormRepository.findById(artId)
                        .orElseThrow(() -> new ResourceNotFoundException("Art form not found: " + artId)))
                .collect(Collectors.toSet());
        f.setArtForms(artForms);
        Festival saved = festivalRepository.save(f);
        log.info("Updated festival {}", saved.getId());
        return toDto(saved);
    }

    @PreAuthorize("hasRole('ORGANIZER')")
    @Transactional
    public void delete(Long id, UserPrincipal currentUser) {
        Festival f = festivalRepository.findByIdAndOrganizerId(id, currentOrganizerId(currentUser))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Festival not found or not owned by you: " + id));
        festivalRepository.delete(f);
        log.info("Deleted festival {}", id);
    }

    private Long currentOrganizerId(UserPrincipal currentUser) {
        return organizerRepository.findByUserId(currentUser.getId())
                .map(Organizer::getId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer profile not found for user " + currentUser.getId()));
    }

    private FestivalDto toDto(Festival f) {
        return new FestivalDto(
                f.getId(), f.getOrganizer().getId(), f.getOrganizer().getOrganizationName(),
                f.getName(), f.getDescription(), f.getDistrict(),
                f.getLatitude(), f.getLongitude(),
                f.getStartDate(), f.getEndDate(),
                f.getArtForms().stream().map(ArtForm::getName).sorted().collect(Collectors.toList()));
    }
}

package com.folkbridge.organizer.service;

import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.organizer.dto.OrganizerMeDto;
import com.folkbridge.organizer.dto.OrganizerUpdateRequest;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrganizerService {

    private static final Logger log = LoggerFactory.getLogger(OrganizerService.class);

    private final OrganizerRepository organizerRepository;

    public OrganizerService(OrganizerRepository organizerRepository) {
        this.organizerRepository = organizerRepository;
    }

    public OrganizerMeDto getMe(UserPrincipal currentUser) {
        Organizer o = organizerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer profile not found for user " + currentUser.getId()));
        return toMeDto(o);
    }

    @Transactional
    public OrganizerMeDto updateMe(UserPrincipal currentUser, OrganizerUpdateRequest request) {
        Organizer o = organizerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organizer profile not found for user " + currentUser.getId()));
        o.setOrganizationName(request.organizationName());
        o.setDistrict(request.district());
        o.setPhone(request.phone());
        Organizer saved = organizerRepository.save(o);
        log.info("Updated organizer profile {}", saved.getId());
        return toMeDto(saved);
    }

    private OrganizerMeDto toMeDto(Organizer o) {
        return new OrganizerMeDto(
                o.getId(), o.getUser().getId(), o.getUser().getEmail(), o.getUser().getRole().name(),
                o.getOrganizationName(), o.getDistrict(), o.getPhone());
    }
}

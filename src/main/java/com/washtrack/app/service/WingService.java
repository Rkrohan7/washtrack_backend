package com.washtrack.app.service;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.WingDto;
import com.washtrack.app.dto.WingRequest;
import com.washtrack.app.model.Society;
import com.washtrack.app.model.Wing;
import com.washtrack.app.repository.WingRepository;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WingService {

    private final WingRepository wingRepository;
    private final SocietyService societyService;
    private final CurrentUser currentUser;

    public List<WingDto> list(Long societyId) {
        if (societyId != null) {
            societyService.findAuthorized(societyId);
            return wingRepository.findAllBySocietyId(societyId).stream()
                    .map(WingDto::from)
                    .toList();
        }
        return List.of();
    }

    public WingDto get(Long id) {
        Wing w = findAuthorized(id);
        return WingDto.from(w);
    }

    @Transactional
    public WingDto create(WingRequest req) {
        Society society = societyService.findAuthorized(req.getSocietyId());
        if (wingRepository.existsBySocietyIdAndName(req.getSocietyId(), req.getName())) {
            throw new ConflictException("Wing name already exists in this society: " + req.getName());
        }
        Wing w = Wing.builder()
                .society(society)
                .name(req.getName())
                .totalFloors(req.getTotalFloors())
                .flatsPerFloor(req.getFlatsPerFloor())
                .status(req.getStatus() != null ? req.getStatus() : Status.ACTIVE)
                .build();
        return WingDto.from(wingRepository.save(w));
    }

    @Transactional
    public WingDto update(Long id, WingRequest req) {
        Wing w = findAuthorized(id);
        if (!w.getName().equals(req.getName()) && wingRepository.existsBySocietyIdAndName(w.getSociety().getId(), req.getName())) {
            throw new ConflictException("Wing name already exists in this society: " + req.getName());
        }
        w.setName(req.getName());
        if (req.getTotalFloors() != null) w.setTotalFloors(req.getTotalFloors());
        if (req.getFlatsPerFloor() != null) w.setFlatsPerFloor(req.getFlatsPerFloor());
        if (req.getStatus() != null) w.setStatus(req.getStatus());
        return WingDto.from(wingRepository.save(w));
    }

    @Transactional
    public void delete(Long id) {
        Wing w = findAuthorized(id);
        wingRepository.delete(w);
    }

    public Wing findAuthorized(Long id) {
        Wing w = wingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wing", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessSociety(w.getSociety().getId())) {
            throw new ResourceNotFoundException("Wing", id.toString());
        }
        return w;
    }
}

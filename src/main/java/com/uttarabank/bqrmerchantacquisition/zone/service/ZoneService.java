package com.uttarabank.bqrmerchantacquisition.zone.service;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.branch.dto.BranchResponseDto;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.zone.Zone;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.zone.dto.ZoneDto;
import com.uttarabank.bqrmerchantacquisition.zone.repository.ZoneRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;
    private final BranchRepository branchRepository;
    private final AuditService auditService;

    public ZoneService(ZoneRepository zoneRepository,
                       BranchRepository branchRepository,
                       AuditService auditService) {
        this.zoneRepository = zoneRepository;
        this.branchRepository = branchRepository;
        this.auditService = auditService;
    }

    private String getCurrentActor() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                return auth.getName();
            }
        } catch (Exception ignored) {}
        return "SYSTEM";
    }

    @Transactional(readOnly = true)
    public List<ZoneDto> getAllZones() {
        List<Branch> allBranches = branchRepository.findAll();
        Map<String, Long> branchCountByZoneId = allBranches.stream()
                .filter(b -> b.getZoneId() != null && !b.getZoneId().isBlank())
                .collect(Collectors.groupingBy(Branch::getZoneId, Collectors.counting()));

        return zoneRepository.findAllByOrderByZoneCodeAsc().stream()
                .map(z -> mapToDto(z, branchCountByZoneId.getOrDefault(z.getZoneCode(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ZoneDto> getActiveZones() {
        return zoneRepository.findByStatusTrueOrderByZoneNameAsc().stream()
                .map(z -> mapToDto(z, 0L))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ZoneDto getZoneById(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Zone not found with ID: " + id));
        long count = branchRepository.findAll().stream()
                .filter(b -> zone.getZoneCode().equalsIgnoreCase(b.getZoneId()))
                .count();
        return mapToDto(zone, count);
    }

    @Transactional(readOnly = true)
    public List<BranchResponseDto> getBranchesForZone(Long zoneId) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new BusinessException("Zone not found with ID: " + zoneId));

        return branchRepository.findAll().stream()
                .filter(b -> zone.getZoneCode().equalsIgnoreCase(b.getZoneId()))
                .map(b -> BranchResponseDto.builder()
                        .id(b.getId())
                        .branchCode(b.getBranchCode())
                        .branchName(b.getBranchName())
                        .address(b.getAddress())
                        .status(b.isStatus())
                        .zoneId(b.getZoneId())
                        .zoneName(b.getZoneName())
                        .district(b.getDistrict())
                        .routingNumber(b.getRoutingNumber())
                        .phone(b.getPhone())
                        .email(b.getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public void createZone(ZoneDto dto) {
        String code = dto.getZoneCode() != null ? dto.getZoneCode().trim() : "";
        String name = dto.getZoneName() != null ? dto.getZoneName().trim() : "";

        if (code.isBlank() || name.isBlank()) {
            throw new BusinessException("Zone Code and Zone Name are required.");
        }

        if (zoneRepository.existsByZoneCode(code)) {
            throw new BusinessException("Zone Code '" + code + "' already exists.");
        }

        Zone zone = Zone.builder()
                .zoneCode(code)
                .zoneName(name)
                .description(dto.getDescription() != null ? dto.getDescription().trim() : "")
                .status(dto.getStatus() != null ? dto.getStatus() : true)
                .build();

        zoneRepository.save(zone);

        auditService.log(getCurrentActor(), "ZONE_CREATE", "Zone", zone.getZoneCode(),
                "Created administrative zone '" + zone.getZoneName() + "' [Code: " + zone.getZoneCode() + "]");
    }

    @Transactional
    public void updateZone(Long id, ZoneDto dto) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Zone not found with ID: " + id));

        String code = dto.getZoneCode() != null ? dto.getZoneCode().trim() : "";
        String name = dto.getZoneName() != null ? dto.getZoneName().trim() : "";

        if (code.isBlank() || name.isBlank()) {
            throw new BusinessException("Zone Code and Zone Name are required.");
        }

        if (zoneRepository.existsByZoneCodeAndIdNot(code, id)) {
            throw new BusinessException("Zone Code '" + code + "' is already used by another zone.");
        }

        String oldCode = zone.getZoneCode();
        zone.setZoneCode(code);
        zone.setZoneName(name);
        zone.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");
        if (dto.getStatus() != null) {
            zone.setStatus(dto.getStatus());
        }

        zoneRepository.save(zone);

        // Keep mapped branches synchronized with new zone name if changed
        if (!oldCode.equalsIgnoreCase(code) || !zone.getZoneName().equalsIgnoreCase(name)) {
            List<Branch> mapped = branchRepository.findAll().stream()
                    .filter(b -> oldCode.equalsIgnoreCase(b.getZoneId()))
                    .collect(Collectors.toList());
            for (Branch b : mapped) {
                b.setZoneId(code);
                b.setZoneName(name);
            }
            branchRepository.saveAll(mapped);
        }

        auditService.log(getCurrentActor(), "ZONE_UPDATE", "Zone", zone.getZoneCode(),
                "Updated administrative zone '" + zone.getZoneName() + "' [Code: " + zone.getZoneCode() + "]");
    }

    @Transactional
    public boolean toggleZoneStatus(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Zone not found with ID: " + id));

        boolean newStatus = !Boolean.TRUE.equals(zone.getStatus());
        zone.setStatus(newStatus);
        zoneRepository.save(zone);

        auditService.log(getCurrentActor(), "ZONE_STATUS_CHANGE", "Zone", zone.getZoneCode(),
                "Changed status of zone '" + zone.getZoneName() + "' to " + (newStatus ? "ACTIVE" : "INACTIVE"));

        return newStatus;
    }

    @Transactional
    public void deleteZone(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Zone not found with ID: " + id));

        long branchCount = branchRepository.findAll().stream()
                .filter(b -> zone.getZoneCode().equalsIgnoreCase(b.getZoneId()))
                .count();

        if (branchCount > 0) {
            throw new BusinessException("Cannot delete Zone '" + zone.getZoneName() + "' because "
                    + branchCount + " branch(es) are currently mapped to it.");
        }

        zoneRepository.delete(zone);

        auditService.log(getCurrentActor(), "ZONE_DELETE", "Zone", zone.getZoneCode(),
                "Deleted administrative zone '" + zone.getZoneName() + "' [Code: " + zone.getZoneCode() + "]");
    }

    private ZoneDto mapToDto(Zone zone, long branchCount) {
        return ZoneDto.builder()
                .id(zone.getId())
                .zoneCode(zone.getZoneCode())
                .zoneName(zone.getZoneName())
                .description(zone.getDescription())
                .status(zone.getStatus())
                .createdAt(zone.getCreatedAt())
                .branchCount(branchCount)
                .build();
    }
}

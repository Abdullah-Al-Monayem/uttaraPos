package com.uttarabank.bqrmerchantacquisition.system.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.domain.location.Division;
import com.uttarabank.bqrmerchantacquisition.domain.location.DivisionRepository;
import com.uttarabank.bqrmerchantacquisition.domain.reference.MccCode;
import com.uttarabank.bqrmerchantacquisition.domain.reference.MccCodeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApplicationLookupConfigServiceImpl implements ApplicationLookupConfigService {

    private final BusinessTypeRepository businessTypeRepository;
    private final TerminalTypeRepository terminalTypeRepository;
    private final DistrictRepository districtRepository;
    private final DivisionRepository divisionRepository;
    private final MccCodeRepository mccCodeRepository;

    public ApplicationLookupConfigServiceImpl(BusinessTypeRepository businessTypeRepository,
                                             TerminalTypeRepository terminalTypeRepository,
                                             DistrictRepository districtRepository,
                                             DivisionRepository divisionRepository,
                                             MccCodeRepository mccCodeRepository) {
        this.businessTypeRepository = businessTypeRepository;
        this.terminalTypeRepository = terminalTypeRepository;
        this.districtRepository = districtRepository;
        this.divisionRepository = divisionRepository;
        this.mccCodeRepository = mccCodeRepository;
    }

    // ================= Business Types =================

    @Override
    @Transactional(readOnly = true)
    public List<BusinessType> getAllBusinessTypes() {
        return businessTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public BusinessType getBusinessTypeById(Long id) {
        return businessTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Business type not found with ID: " + id));
    }

    @Override
    public BusinessType saveBusinessType(Long id, String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Business type description cannot be empty.");
        }
        String cleanDesc = description.trim();

        Optional<BusinessType> existing = businessTypeRepository.findByDescriptionIgnoreCase(cleanDesc);
        if (existing.isPresent() && (id == null || !existing.get().getId().equals(id))) {
            throw new IllegalArgumentException("Business type '" + cleanDesc + "' already exists.");
        }

        BusinessType entity;
        if (id != null) {
            entity = getBusinessTypeById(id);
            entity.setDescription(cleanDesc);
        } else {
            long nextId = businessTypeRepository.findAll().stream()
                    .mapToLong(BusinessType::getId)
                    .max()
                    .orElse(0L) + 1;
            entity = new BusinessType(nextId, cleanDesc);
        }
        return businessTypeRepository.save(entity);
    }

    @Override
    public void deleteBusinessType(Long id) {
        BusinessType entity = getBusinessTypeById(id);
        try {
            businessTypeRepository.delete(entity);
            businessTypeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Cannot delete business type '" + entity.getDescription() + "' because it is linked to existing applications.");
        }
    }

    // ================= Merchant Types =================

    @Override
    @Transactional(readOnly = true)
    public List<TerminalType> getAllMerchantTypes() {
        return terminalTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public TerminalType getMerchantTypeById(Long id) {
        return terminalTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Merchant type not found with ID: " + id));
    }

    @Override
    public TerminalType saveMerchantType(Long id, String merchantType) {
        if (merchantType == null || merchantType.trim().isEmpty()) {
            throw new IllegalArgumentException("Merchant type name cannot be empty.");
        }
        String cleanName = merchantType.trim();

        Optional<TerminalType> existing = terminalTypeRepository.findByMerchantTypeIgnoreCase(cleanName);
        if (existing.isPresent() && (id == null || !existing.get().getId().equals(id))) {
            throw new IllegalArgumentException("Merchant type '" + cleanName + "' already exists.");
        }

        TerminalType entity;
        if (id != null) {
            entity = getMerchantTypeById(id);
            entity.setMerchantType(cleanName);
        } else {
            long nextId = terminalTypeRepository.findAll().stream()
                    .mapToLong(TerminalType::getId)
                    .max()
                    .orElse(0L) + 1;
            entity = new TerminalType(nextId, cleanName);
        }
        return terminalTypeRepository.save(entity);
    }

    @Override
    public void deleteMerchantType(Long id) {
        TerminalType entity = getMerchantTypeById(id);
        try {
            terminalTypeRepository.delete(entity);
            terminalTypeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Cannot delete merchant type '" + entity.getMerchantType() + "' because it is linked to existing records.");
        }
    }

    // ================= Districts =================

    @Override
    @Transactional(readOnly = true)
    public List<District> getAllDistricts() {
        return districtRepository.findAllByOrderByDistrictNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public District getDistrictById(Long id) {
        return districtRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("District not found with ID: " + id));
    }

    @Override
    public District saveDistrict(Long id, String districtName, String districtCode, Long divisionId) {
        if (districtName == null || districtName.trim().isEmpty()) {
            throw new IllegalArgumentException("District name cannot be empty.");
        }
        if (districtCode == null || districtCode.trim().isEmpty()) {
            throw new IllegalArgumentException("District code cannot be empty.");
        }
        if (divisionId == null) {
            throw new IllegalArgumentException("Division must be selected.");
        }

        String cleanName = districtName.trim().toUpperCase();
        String cleanCode = districtCode.trim();

        Optional<District> existingByName = districtRepository.findByDistrictNameIgnoreCase(cleanName);
        if (existingByName.isPresent() && (id == null || !existingByName.get().getId().equals(id))) {
            throw new IllegalArgumentException("District with name '" + cleanName + "' already exists.");
        }

        Division division = divisionRepository.findById(divisionId)
                .orElseThrow(() -> new IllegalArgumentException("Selected Division not found with ID: " + divisionId));

        District entity;
        if (id != null) {
            entity = getDistrictById(id);
            entity.setDistrictName(cleanName);
            entity.setDistrictCode(cleanCode);
            entity.setDivision(division);
        } else {
            entity = District.builder()
                    .districtName(cleanName)
                    .districtCode(cleanCode)
                    .division(division)
                    .build();
        }
        return districtRepository.save(entity);
    }

    @Override
    public void deleteDistrict(Long id) {
        District entity = getDistrictById(id);
        try {
            districtRepository.delete(entity);
            districtRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Cannot delete district '" + entity.getDistrictName() + "' because it is linked to existing application(s).");
        }
    }

    // ================= Divisions =================

    @Override
    @Transactional(readOnly = true)
    public List<Division> getAllDivisions() {
        return divisionRepository.findAllByOrderByDivisionNameAsc();
    }

    // ================= MCC Codes =================

    @Override
    @Transactional(readOnly = true)
    public List<MccCode> getAllMccCodes() {
        return mccCodeRepository.findAllByOrderByCodeAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public MccCode getMccCodeById(Long id) {
        return mccCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("MCC code not found with ID: " + id));
    }

    @Override
    public MccCode saveMccCode(Long id, String code, String categoryName, Boolean status) {
        if (code == null || !code.trim().matches("^\\d{4}$")) {
            throw new IllegalArgumentException("MCC Code must be exactly 4 numeric digits (e.g. 5411).");
        }
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("MCC Category name cannot be empty.");
        }

        String cleanCode = code.trim();
        String cleanCategory = categoryName.trim();

        // Check unique code
        List<MccCode> allMcc = mccCodeRepository.findAll();
        for (MccCode existing : allMcc) {
            if (existing.getCode().equalsIgnoreCase(cleanCode) && (id == null || !existing.getId().equals(id))) {
                throw new IllegalArgumentException("MCC Code '" + cleanCode + "' already exists.");
            }
        }

        MccCode entity;
        if (id != null) {
            entity = getMccCodeById(id);
            entity.setCode(cleanCode);
            entity.setCategoryName(cleanCategory);
            if (status != null) {
                entity.setStatus(status);
            }
        } else {
            entity = MccCode.builder()
                    .code(cleanCode)
                    .categoryName(cleanCategory)
                    .status(status != null ? status : true)
                    .build();
        }
        return mccCodeRepository.save(entity);
    }

    @Override
    public void deleteMccCode(Long id) {
        MccCode entity = getMccCodeById(id);
        try {
            mccCodeRepository.delete(entity);
            mccCodeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Cannot delete MCC Code '" + entity.getCode() + "' because it is referenced by existing terminals.");
        }
    }

    @Override
    public MccCode toggleMccCodeStatus(Long id) {
        MccCode entity = getMccCodeById(id);
        entity.setStatus(!entity.isStatus());
        return mccCodeRepository.save(entity);
    }
}

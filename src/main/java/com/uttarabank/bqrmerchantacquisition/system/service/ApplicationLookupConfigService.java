package com.uttarabank.bqrmerchantacquisition.system.service;

import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.Division;
import com.uttarabank.bqrmerchantacquisition.domain.reference.MccCode;

import java.util.List;

public interface ApplicationLookupConfigService {

    // Business Types
    List<BusinessType> getAllBusinessTypes();
    BusinessType getBusinessTypeById(Long id);
    BusinessType saveBusinessType(Long id, String description);
    void deleteBusinessType(Long id);

    // Merchant Types (Terminal Types)
    List<TerminalType> getAllMerchantTypes();
    TerminalType getMerchantTypeById(Long id);
    TerminalType saveMerchantType(Long id, String merchantType);
    void deleteMerchantType(Long id);

    // Districts
    List<District> getAllDistricts();
    District getDistrictById(Long id);
    District saveDistrict(Long id, String districtName, String districtCode, Long divisionId);
    void deleteDistrict(Long id);

    // Divisions
    List<Division> getAllDivisions();

    // MCC Codes
    List<MccCode> getAllMccCodes();
    MccCode getMccCodeById(Long id);
    MccCode saveMccCode(Long id, String code, String categoryName, Boolean status);
    void deleteMccCode(Long id);
    MccCode toggleMccCodeStatus(Long id);
}

package com.uttarabank.bqrmerchantacquisition.requisition.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RequisitionStatus;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.requisition.dto.MerchantSuggestionDto;
import com.uttarabank.bqrmerchantacquisition.requisition.dto.RequisitionFormDto;
import com.uttarabank.bqrmerchantacquisition.requisition.service.RequisitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/requisitions")
@RequiredArgsConstructor
@Slf4j
public class RequisitionController {

    private final RequisitionService requisitionService;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('REQUISITION_VIEW') or hasRole('BRANCH_MAKER') or hasRole('BRANCH_CHECKER') or hasRole('POS_ADMIN') or hasRole('CD_ADMIN') or hasRole('ADMIN')")
    public String index(
            @RequestParam(required = false) RequisitionStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            Principal principal,
            Model model) {

        Long branchId = null;
        if (principal != null) {
            User user = userRepository.findByEmployeeId(principal.getName()).orElse(null);
            if (user != null && user.getRole() != null) {
                String roleName = user.getRole().getName();
                if (roleName.contains("BRANCH") && user.getBranch() != null) {
                    branchId = (long) user.getBranch().getId();
                }
            }
        }

        model.addAttribute("requisitions", requisitionService.searchRequisitions(
                branchId, status, search, PageRequest.of(page, 15, Sort.by("id").descending())));
        model.addAttribute("statuses", RequisitionStatus.values());
        model.addAttribute("activeMenu", "requisitions");

        if (!model.containsAttribute("requisitionForm")) {
            model.addAttribute("requisitionForm", new RequisitionFormDto());
        }

        return "requisition/index";
    }

    @GetMapping("/api/merchant-suggestions")
    @ResponseBody
    public List<MerchantSuggestionDto> getMerchantSuggestions(
            @RequestParam("q") String query,
            Principal principal) {

        Long branchId = null;
        if (principal != null) {
            User user = userRepository.findByEmployeeId(principal.getName()).orElse(null);
            if (user != null && user.getRole() != null) {
                String roleName = user.getRole().getName();
                if (roleName.contains("BRANCH") && user.getBranch() != null) {
                    branchId = (long) user.getBranch().getId();
                }
            }
        }
        return requisitionService.searchMerchantSuggestions(query, branchId);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('REQUISITION_CREATE') or hasRole('BRANCH_MAKER') or hasRole('ADMIN')")
    public String submitRequisition(
            @Valid @ModelAttribute("requisitionForm") RequisitionFormDto formDto,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.requisitionForm", bindingResult);
            redirectAttributes.addFlashAttribute("requisitionForm", formDto);
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed for roll paper requisition.");
            return "redirect:/requisitions";
        }

        try {
            requisitionService.submitRequisition(formDto, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Roll paper requisition submitted successfully.");
        } catch (Exception e) {
            log.error("Failed to submit requisition", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("requisitionForm", formDto);
        }

        return "redirect:/requisitions";
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('REQUISITION_APPROVE') or hasRole('POS_ADMIN') or hasRole('CD_ADMIN') or hasRole('ADMIN')")
    public String approveRequisition(
            @PathVariable Long id,
            @RequestParam(required = false) Integer approvedQty,
            @RequestParam(required = false) String remarks,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            requisitionService.approveRequisitionByPosAdmin(id, approvedQty, remarks, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Requisition #" + id + " approved successfully.");
        } catch (Exception e) {
            log.error("Failed to approve requisition", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/requisitions";
    }

    @PostMapping("/{id}/dispatch")
    @PreAuthorize("hasAuthority('REQUISITION_APPROVE') or hasRole('POS_ADMIN') or hasRole('CD_ADMIN') or hasRole('ADMIN')")
    public String dispatchRequisition(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            requisitionService.dispatchRequisition(id, principal != null ? principal.getName() : "SYSTEM");
            redirectAttributes.addFlashAttribute("successMessage", "Requisition #" + id + " marked as dispatched.");
        } catch (Exception e) {
            log.error("Failed to dispatch requisition", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/requisitions";
    }
}

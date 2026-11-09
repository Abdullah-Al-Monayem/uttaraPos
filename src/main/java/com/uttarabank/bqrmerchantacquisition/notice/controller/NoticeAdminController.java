package com.uttarabank.bqrmerchantacquisition.notice.controller;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticeCategory;
import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticePriority;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeFormDto;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeResponseDto;
import com.uttarabank.bqrmerchantacquisition.notice.service.NoticeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/notices")
@PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'NOTICE_CREATE', 'NOTICE_EDIT', 'NOTICE_DELETE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
public class NoticeAdminController {

    private final NoticeService noticeService;
    private final UserRepository userRepository;

    public NoticeAdminController(NoticeService noticeService, UserRepository userRepository) {
        this.noticeService = noticeService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'NOTICE_CREATE', 'NOTICE_EDIT', 'NOTICE_DELETE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String adminList(@RequestParam(value = "search", required = false) String search,
                            @RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            Model model) {
        Page<NoticeResponseDto> noticesPage = noticeService.getAllNoticesAdmin(
                search, PageRequest.of(page, size, Sort.by("pinned").descending().and(Sort.by("publishedAt").descending()))
        );

        model.addAttribute("noticesPage", noticesPage);
        model.addAttribute("notices", noticesPage.getContent());
        model.addAttribute("search", search);
        model.addAttribute("categories", NoticeCategory.values());
        model.addAttribute("priorities", NoticePriority.values());
        model.addAttribute("noticeForm", new NoticeFormDto());
        model.addAttribute("activeMenu", "notice-management");

        return "notice/admin-index";
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyAuthority('NOTICE_CREATE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String createNotice(@Valid @ModelAttribute("noticeForm") NoticeFormDto formDto,
                               BindingResult bindingResult,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/notices";
        }

        try {
            User currentUser = getCurrentUser(userDetails);
            noticeService.createNotice(formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Notice published successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/notices";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyAuthority('NOTICE_EDIT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String updateNotice(@PathVariable Long id,
                               @Valid @ModelAttribute("noticeForm") NoticeFormDto formDto,
                               BindingResult bindingResult,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/notices";
        }

        try {
            User currentUser = getCurrentUser(userDetails);
            noticeService.updateNotice(id, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Notice updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/notices";
    }

    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyAuthority('NOTICE_EDIT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String toggleStatus(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser(userDetails);
            noticeService.toggleActiveStatus(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Notice status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/notices";
    }

    @PostMapping("/{id}/toggle-pin")
    @PreAuthorize("hasAnyAuthority('NOTICE_EDIT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String togglePin(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser(userDetails);
            noticeService.togglePinnedStatus(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Notice pin status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/notices";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyAuthority('NOTICE_DELETE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String deleteNotice(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser(userDetails);
            noticeService.deleteNotice(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Notice deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/notices";
    }

    private User getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) return null;
        return userRepository.findByUsername(userDetails.getUsername()).orElse(null);
    }
}

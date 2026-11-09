package com.uttarabank.bqrmerchantacquisition.notice.controller;

import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeResponseDto;
import com.uttarabank.bqrmerchantacquisition.notice.service.NoticeService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/notices")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'BRANCH_MAKER', 'BRANCH_CHECKER', 'POS_ADMIN', 'CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'AUDITOR', 'ROLE_AUDITOR')")
    public String viewNotices(@RequestParam(value = "search", required = false) String search,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "10") int size,
                              Model model) {
        Page<NoticeResponseDto> noticesPage = noticeService.getActiveNotices(
                search, PageRequest.of(page, size, Sort.by("pinned").descending().and(Sort.by("publishedAt").descending()))
        );

        model.addAttribute("noticesPage", noticesPage);
        model.addAttribute("notices", noticesPage.getContent());
        model.addAttribute("search", search);
        model.addAttribute("activeMenu", "notices");

        return "notice/index";
    }

    @GetMapping("/{id}/api")
    @ResponseBody
    @PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'BRANCH_MAKER', 'BRANCH_CHECKER', 'POS_ADMIN', 'CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'AUDITOR', 'ROLE_AUDITOR')")
    public ResponseEntity<NoticeResponseDto> getNoticeJson(@PathVariable Long id) {
        NoticeResponseDto notice = noticeService.getNoticeById(id);
        return ResponseEntity.ok(notice);
    }

    @GetMapping("/{id}/download-pdf")
    @PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'BRANCH_MAKER', 'BRANCH_CHECKER', 'POS_ADMIN', 'CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'AUDITOR', 'ROLE_AUDITOR')")
    public ResponseEntity<Resource> downloadNoticePdf(@PathVariable Long id) {
        NoticeResponseDto notice = noticeService.getNoticeById(id);
        Resource resource = noticeService.getNoticePdfResource(id);

        String downloadFileName = notice.getPdfFileName() != null ? notice.getPdfFileName() : ("Notice_" + id + ".pdf");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadFileName + "\"")
                .body(resource);
    }

    @GetMapping("/{id}/preview-pdf")
    @PreAuthorize("hasAnyAuthority('NOTICE_VIEW', 'BRANCH_MAKER', 'BRANCH_CHECKER', 'POS_ADMIN', 'CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'AUDITOR', 'ROLE_AUDITOR')")
    public ResponseEntity<Resource> previewNoticePdf(@PathVariable Long id) {
        NoticeResponseDto notice = noticeService.getNoticeById(id);
        Resource resource = noticeService.getNoticePdfResource(id);

        String previewFileName = notice.getPdfFileName() != null ? notice.getPdfFileName() : ("Notice_" + id + ".pdf");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + previewFileName + "\"")
                .body(resource);
    }
}

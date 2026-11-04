package com.uttarabank.bqrmerchantacquisition.notice.service;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException;
import com.uttarabank.bqrmerchantacquisition.notice.domain.Notice;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeFormDto;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeResponseDto;
import com.uttarabank.bqrmerchantacquisition.notice.repository.NoticeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NoticeServiceImpl implements NoticeService {

    private static final long MAX_FILE_SIZE_BYTES = 1024 * 1024; // 1 MB
    private final Path noticeUploadLocation = Paths.get("uploads/notices").toAbsolutePath().normalize();

    private final NoticeRepository noticeRepository;
    private final AuditService auditService;

    public NoticeServiceImpl(NoticeRepository noticeRepository, AuditService auditService) {
        this.noticeRepository = noticeRepository;
        this.auditService = auditService;
        try {
            Files.createDirectories(this.noticeUploadLocation);
        } catch (IOException e) {
            log.error("Could not initialize notices storage folder", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoticeResponseDto> getActiveNoticesForDisplay(int limit) {
        return noticeRepository.findAllActiveForDisplay().stream()
                .limit(limit > 0 ? limit : 5)
                .map(NoticeResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NoticeResponseDto> getActiveNotices(String keyword, Pageable pageable) {
        String query = (keyword != null) ? keyword.trim() : "";
        return noticeRepository.searchActiveNotices(query, pageable).map(NoticeResponseDto::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NoticeResponseDto> getAllNoticesAdmin(String keyword, Pageable pageable) {
        String query = (keyword != null) ? keyword.trim() : "";
        return noticeRepository.searchAllNoticesAdmin(query, pageable).map(NoticeResponseDto::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public NoticeResponseDto getNoticeById(Long id) {
        return NoticeResponseDto.fromEntity(getNoticeEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Notice getNoticeEntityById(Long id) {
        return noticeRepository.findByIdWithCreator(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found with ID: " + id));
    }

    @Override
    @Transactional
    public NoticeResponseDto createNotice(NoticeFormDto formDto, User currentUser) {
        Notice notice = Notice.builder()
                .title(formDto.getTitle().trim())
                .content(formDto.getContent().trim())
                .priority(formDto.getPriority())
                .category(formDto.getCategory())
                .active(formDto.isActive())
                .pinned(formDto.isPinned())
                .publishedAt(LocalDateTime.now())
                .createdBy(currentUser)
                .build();

        handlePdfAttachment(notice, formDto.getPdfFile());

        Notice savedNotice = noticeRepository.save(notice);

        auditService.log(
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "CREATE_NOTICE",
                "Notice",
                String.valueOf(savedNotice.getId()),
                "Published notice: " + savedNotice.getTitle() + " | Priority: " + savedNotice.getPriority() + (savedNotice.hasPdf() ? " (PDF Attached)" : "")
        );

        return NoticeResponseDto.fromEntity(savedNotice);
    }

    @Override
    @Transactional
    public NoticeResponseDto updateNotice(Long id, NoticeFormDto formDto, User currentUser) {
        Notice notice = getNoticeEntityById(id);

        notice.setTitle(formDto.getTitle().trim());
        notice.setContent(formDto.getContent().trim());
        notice.setPriority(formDto.getPriority());
        notice.setCategory(formDto.getCategory());
        notice.setActive(formDto.isActive());
        notice.setPinned(formDto.isPinned());

        if (formDto.isRemoveExistingPdf()) {
            deletePhysicalPdfFile(notice.getPdfFilePath());
            notice.setPdfFileName(null);
            notice.setPdfFilePath(null);
            notice.setPdfFileSize(null);
        }

        if (formDto.getPdfFile() != null && !formDto.getPdfFile().isEmpty()) {
            deletePhysicalPdfFile(notice.getPdfFilePath());
            handlePdfAttachment(notice, formDto.getPdfFile());
        }

        Notice updatedNotice = noticeRepository.save(notice);

        auditService.log(
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "UPDATE_NOTICE",
                "Notice",
                String.valueOf(updatedNotice.getId()),
                "Updated notice details: " + updatedNotice.getTitle()
        );

        return NoticeResponseDto.fromEntity(updatedNotice);
    }

    @Override
    @Transactional
    public void toggleActiveStatus(Long id, User currentUser) {
        Notice notice = getNoticeEntityById(id);
        notice.setActive(!notice.isActive());
        noticeRepository.save(notice);

        auditService.log(
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "TOGGLE_NOTICE_STATUS",
                "Notice",
                String.valueOf(notice.getId()),
                "Changed notice active state to: " + (notice.isActive() ? "ACTIVE" : "INACTIVE") + " | " + notice.getTitle()
        );
    }

    @Override
    @Transactional
    public void togglePinnedStatus(Long id, User currentUser) {
        Notice notice = getNoticeEntityById(id);
        notice.setPinned(!notice.isPinned());
        noticeRepository.save(notice);

        auditService.log(
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "TOGGLE_NOTICE_PIN",
                "Notice",
                String.valueOf(notice.getId()),
                "Changed notice pin state to: " + (notice.isPinned() ? "PINNED" : "UNPINNED") + " | " + notice.getTitle()
        );
    }

    @Override
    @Transactional
    public void deleteNotice(Long id, User currentUser) {
        Notice notice = getNoticeEntityById(id);
        deletePhysicalPdfFile(notice.getPdfFilePath());
        noticeRepository.delete(notice);

        auditService.log(
                currentUser != null ? currentUser.getUsername() : "SYSTEM",
                "DELETE_NOTICE",
                "Notice",
                String.valueOf(id),
                "Deleted notice and associated PDF attachment: " + notice.getTitle()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getNoticePdfResource(Long id) {
        Notice notice = getNoticeEntityById(id);
        if (!notice.hasPdf()) {
            throw new ResourceNotFoundException("No PDF attachment found for Notice #" + id);
        }

        File file = new File(notice.getPdfFilePath());
        if (!file.exists() || !file.canRead()) {
            throw new ResourceNotFoundException("Notice PDF file is missing or unreadable from storage");
        }

        return new FileSystemResource(file);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveNotices() {
        return noticeRepository.countByActiveTrue();
    }

    private void handlePdfAttachment(Notice notice, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return;
        }

        // 1. Validate file extension (.pdf)
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new BusinessException("Invalid file format. Notice attachment must be a PDF document (.pdf).");
        }

        // 2. Validate file size (max 1 MB)
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            double kb = file.getSize() / 1024.0;
            throw new BusinessException("Notice PDF size exceeds the maximum limit of 1 MB. Current size: " + String.format("%.1f", kb) + " KB.");
        }

        // 3. Validate genuine PDF magic bytes (%PDF)
        if (!isValidPdfMagicBytes(file)) {
            throw new BusinessException("Invalid file content. The uploaded file is not a valid PDF document.");
        }

        try {
            Files.createDirectories(this.noticeUploadLocation);
            String storedFileName = "NOTICE_" + System.currentTimeMillis() + "_" + sanitizeFileName(originalFileName);
            Path targetPath = this.noticeUploadLocation.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            notice.setPdfFileName(originalFileName);
            notice.setPdfFilePath(targetPath.toString());
            notice.setPdfFileSize(file.getSize());
        } catch (IOException e) {
            log.error("Failed to store notice PDF attachment", e);
            throw new BusinessException("Failed to save PDF attachment: " + e.getMessage());
        }
    }

    private void deletePhysicalPdfFile(String filePath) {
        if (filePath != null && !filePath.isBlank()) {
            try {
                Path path = Paths.get(filePath);
                Files.deleteIfExists(path);
            } catch (Exception e) {
                log.warn("Could not delete physical notice PDF at: {}", filePath, e);
            }
        }
    }

    private boolean isValidPdfMagicBytes(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead = is.read(buffer, 0, buffer.length);
            if (bytesRead < 4) {
                return false;
            }
            // Standard PDF magic bytes: 0x25 ('%'), 0x50 ('P'), 0x44 ('D'), 0x46 ('F') anywhere in first 1024 bytes
            for (int i = 0; i <= bytesRead - 4; i++) {
                if (buffer[i] == 0x25 && buffer[i + 1] == 0x50 && buffer[i + 2] == 0x44 && buffer[i + 3] == 0x46) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null) return "document.pdf";
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}

package com.uttarabank.bqrmerchantacquisition.notice.dto;

import com.uttarabank.bqrmerchantacquisition.notice.domain.Notice;
import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticeCategory;
import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticePriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeResponseDto {

    private Long id;
    private String title;
    private String content;
    private String snippet;
    private NoticePriority priority;
    private NoticeCategory category;
    private String pdfFileName;
    private Long pdfFileSize;
    private String formattedFileSize;
    private boolean hasPdf;
    private boolean active;
    private boolean pinned;
    private LocalDateTime publishedAt;
    private String publisherName;
    private String publisherRole;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getCreatorName() {
        return publisherName;
    }

    public static NoticeResponseDto fromEntity(Notice notice) {
        if (notice == null) return null;

        String rawContent = notice.getContent() != null ? notice.getContent().trim() : "";
        String snippet = rawContent.length() > 140 ? rawContent.substring(0, 137) + "..." : rawContent;

        String formattedSize = null;
        if (notice.getPdfFileSize() != null && notice.getPdfFileSize() > 0) {
            double kb = notice.getPdfFileSize() / 1024.0;
            if (kb < 1000) {
                formattedSize = String.format("%.1f KB", kb);
            } else {
                formattedSize = String.format("%.2f MB", kb / 1024.0);
            }
        }

        String pubName = notice.getCreatedBy() != null ? notice.getCreatedBy().getFullName() : "Admin";
        String pubRole = notice.getCreatedBy() != null && notice.getCreatedBy().getRole() != null 
                ? notice.getCreatedBy().getRole().getName() : "System Admin";

        return NoticeResponseDto.builder()
                .id(notice.getId())
                .title(notice.getTitle())
                .content(rawContent)
                .snippet(snippet)
                .priority(notice.getPriority())
                .category(notice.getCategory())
                .pdfFileName(notice.getPdfFileName())
                .pdfFileSize(notice.getPdfFileSize())
                .formattedFileSize(formattedSize)
                .hasPdf(notice.hasPdf())
                .active(notice.isActive())
                .pinned(notice.isPinned())
                .publishedAt(notice.getPublishedAt())
                .publisherName(pubName)
                .publisherRole(pubRole)
                .createdAt(notice.getCreatedAt())
                .updatedAt(notice.getUpdatedAt())
                .build();
    }
}

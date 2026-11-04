package com.uttarabank.bqrmerchantacquisition.notice.dto;

import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticeCategory;
import com.uttarabank.bqrmerchantacquisition.notice.domain.NoticePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeFormDto {

    private Long id;

    @NotBlank(message = "Notice title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotBlank(message = "Notice instructions or content is required")
    private String content;

    @NotNull(message = "Please select notice priority")
    @Builder.Default
    private NoticePriority priority = NoticePriority.NORMAL;

    @NotNull(message = "Please select notice category")
    @Builder.Default
    private NoticeCategory category = NoticeCategory.GENERAL;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private boolean pinned = false;

    private MultipartFile pdfFile;

    private boolean removeExistingPdf;
}

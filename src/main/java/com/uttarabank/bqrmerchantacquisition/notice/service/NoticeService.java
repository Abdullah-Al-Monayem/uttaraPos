package com.uttarabank.bqrmerchantacquisition.notice.service;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.notice.domain.Notice;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeFormDto;
import com.uttarabank.bqrmerchantacquisition.notice.dto.NoticeResponseDto;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NoticeService {

    List<NoticeResponseDto> getActiveNoticesForDisplay(int limit);

    Page<NoticeResponseDto> getActiveNotices(String keyword, Pageable pageable);

    Page<NoticeResponseDto> getAllNoticesAdmin(String keyword, Pageable pageable);

    NoticeResponseDto getNoticeById(Long id);

    Notice getNoticeEntityById(Long id);

    NoticeResponseDto createNotice(NoticeFormDto formDto, User currentUser);

    NoticeResponseDto updateNotice(Long id, NoticeFormDto formDto, User currentUser);

    void toggleActiveStatus(Long id, User currentUser);

    void togglePinnedStatus(Long id, User currentUser);

    void deleteNotice(Long id, User currentUser);

    Resource getNoticePdfResource(Long id);

    long countActiveNotices();
}

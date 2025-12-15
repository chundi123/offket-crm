package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.BulkMessageRequestDto;
import com.offket.crm.whatsapp.dto.BulkMessageResponseDto;

public interface BulkMessagingService {
    BulkMessageResponseDto createBulkMessage(BulkMessageRequestDto request);
    BulkMessageResponseDto getBulkMessageStatus(Long bulkMessageId);
    void processBulkMessage(Long bulkMessageId);
    void cancelBulkMessage(Long bulkMessageId);
}


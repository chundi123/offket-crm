package com.offket.crm.whatsapp.service;

import com.offket.crm.whatsapp.dto.WhatsappBroadcastDto;
import com.offket.crm.whatsapp.dto.WhatsappBroadcastRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WhatsappBroadcastService {
    WhatsappBroadcastDto createBroadcast(WhatsappBroadcastRequestDto requestDto);
    WhatsappBroadcastDto getBroadcastById(Long id);
    Page<WhatsappBroadcastDto> getBroadcastsByAccount(Long accountId, Pageable pageable);
    WhatsappBroadcastDto updateBroadcast(Long id, WhatsappBroadcastRequestDto requestDto);
    void deleteBroadcast(Long id);
    void scheduleBroadcast(Long id);
    void cancelBroadcast(Long id);
    void processScheduledBroadcasts();
    List<WhatsappBroadcastDto> getPendingBroadcasts();
}
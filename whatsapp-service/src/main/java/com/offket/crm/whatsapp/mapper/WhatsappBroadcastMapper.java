package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappBroadcastDto;
import com.offket.crm.whatsapp.model.WhatsappBroadcast;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WhatsappBroadcastMapper {

    public WhatsappBroadcastDto toDto(WhatsappBroadcast broadcast) {
        if (broadcast == null) {
            return null;
        }

        WhatsappBroadcastDto dto = new WhatsappBroadcastDto();
        dto.setId(broadcast.getId());
        dto.setAccountId(broadcast.getAccount() != null ? broadcast.getAccount().getId() : null);
        dto.setName(broadcast.getName());
        dto.setMessageContent(broadcast.getMessageContent());
        dto.setRecipientFilters(broadcast.getRecipientFilters());
        dto.setTotalRecipients(broadcast.getTotalRecipients());
        dto.setSentCount(broadcast.getSentCount());
        dto.setDeliveredCount(broadcast.getDeliveredCount());
        dto.setReadCount(broadcast.getReadCount());
        dto.setFailedCount(broadcast.getFailedCount());
        dto.setStatus(broadcast.getStatus());
        dto.setScheduledTime(broadcast.getScheduledTime());
        dto.setCompletedTime(broadcast.getCompletedTime());
        dto.setCreatedBy(broadcast.getCreatedBy());
        dto.setUpdatedBy(broadcast.getUpdatedBy());
        dto.setCreatedAt(broadcast.getCreatedAt());
        dto.setUpdatedAt(broadcast.getUpdatedAt());

        return dto;
    }

    public WhatsappBroadcast toEntity(WhatsappBroadcastDto dto) {
        if (dto == null) {
            return null;
        }

        WhatsappBroadcast broadcast = new WhatsappBroadcast();
        broadcast.setId(dto.getId());
        broadcast.setName(dto.getName());
        broadcast.setMessageContent(dto.getMessageContent());
        broadcast.setRecipientFilters(dto.getRecipientFilters());
        broadcast.setTotalRecipients(dto.getTotalRecipients());
        broadcast.setSentCount(dto.getSentCount());
        broadcast.setDeliveredCount(dto.getDeliveredCount());
        broadcast.setReadCount(dto.getReadCount());
        broadcast.setFailedCount(dto.getFailedCount());
        broadcast.setStatus(dto.getStatus());
        broadcast.setScheduledTime(dto.getScheduledTime());
        broadcast.setCompletedTime(dto.getCompletedTime());
        broadcast.setCreatedBy(dto.getCreatedBy());
        broadcast.setUpdatedBy(dto.getUpdatedBy());
        broadcast.setCreatedAt(dto.getCreatedAt());
        broadcast.setUpdatedAt(dto.getUpdatedAt());

        return broadcast;
    }

    public List<WhatsappBroadcastDto> toDtoList(List<WhatsappBroadcast> broadcasts) {
        return broadcasts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappWebhookDto;
import com.offket.crm.whatsapp.model.WhatsappWebhook;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WhatsappWebhookMapper {
    WhatsappWebhookDto toDto(WhatsappWebhook webhook);
    WhatsappWebhook toEntity(WhatsappWebhookDto webhookDto);
}
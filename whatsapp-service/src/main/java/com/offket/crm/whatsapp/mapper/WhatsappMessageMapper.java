package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappMessageDto;
import com.offket.crm.whatsapp.model.WhatsappMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WhatsappMessageMapper {
    WhatsappMessageMapper INSTANCE = Mappers.getMapper(WhatsappMessageMapper.class);

    @Mapping(target = "accountId", ignore = true)
    @Mapping(target = "chatSessionId", source = "chatSessionId")
    @Mapping(target = "direction", ignore = true)
    @Mapping(target = "mediaMimeType", ignore = true)
    @Mapping(target = "mediaSha256", ignore = true)
    @Mapping(target = "mediaEncryptionKey", ignore = true)
    @Mapping(target = "mediaFilename", ignore = true)
    @Mapping(target = "errorCode", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "sentAt", source = "createdAt")
    @Mapping(target = "deliveredAt", ignore = true)
    @Mapping(target = "readAt", ignore = true)
    WhatsappMessageDto toDto(WhatsappMessage message);

    @Mapping(target = "chatSessionId", source = "chatSessionId")
    @Mapping(target = "fromPhoneNumber", ignore = true)
    @Mapping(target = "toPhoneNumber", ignore = true)
    @Mapping(target = "fromMe", ignore = true)
    @Mapping(target = "mediaUrl", ignore = true)
    @Mapping(target = "mediaId", ignore = true)
    @Mapping(target = "caption", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    @Mapping(target = "retryCount", ignore = true)
    @Mapping(target = "templateName", ignore = true)
    @Mapping(target = "templateLanguage", ignore = true)
    @Mapping(target = "templateParams", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "sentiment", ignore = true)
    @Mapping(target = "leadScore", ignore = true)
    @Mapping(target = "summary", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    WhatsappMessage toEntity(WhatsappMessageDto dto);

    default java.util.List<WhatsappMessageDto> toDtoList(java.util.List<WhatsappMessage> messages) {
        return messages.stream().map(this::toDto).toList();
    }
}
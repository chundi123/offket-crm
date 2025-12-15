package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappChatSessionDto;
import com.offket.crm.whatsapp.model.WhatsappChatSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WhatsappChatSessionMapper {
    WhatsappChatSessionMapper INSTANCE = Mappers.getMapper(WhatsappChatSessionMapper.class);

    @Mapping(target = "accountId", source = "account.id")
    WhatsappChatSessionDto toDto(WhatsappChatSession session);

    @Mapping(target = "account", ignore = true)
    WhatsappChatSession toEntity(WhatsappChatSessionDto dto);
}
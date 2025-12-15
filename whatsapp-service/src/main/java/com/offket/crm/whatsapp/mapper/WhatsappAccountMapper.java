package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappAccountDto;
import com.offket.crm.whatsapp.model.WhatsappAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WhatsappAccountMapper {
    WhatsappAccountMapper INSTANCE = Mappers.getMapper(WhatsappAccountMapper.class);

    @Mapping(target = "qualityRating", expression = "java(account.getQualityRating() != null ? account.getQualityRating().name() : null)")
    @Mapping(target = "status", expression = "java(account.getStatus() != null ? account.getStatus().name() : null)")
    WhatsappAccountDto toDto(WhatsappAccount account);

    @Mapping(target = "qualityRating", expression = "java(dto.getQualityRating() != null ? com.offket.crm.whatsapp.model.WhatsappAccount.QualityRating.valueOf(dto.getQualityRating()) : null)")
    @Mapping(target = "status", expression = "java(dto.getStatus() != null ? com.offket.crm.whatsapp.model.WhatsappAccount.AccountStatus.valueOf(dto.getStatus()) : null)")
    WhatsappAccount toEntity(WhatsappAccountDto dto);
}
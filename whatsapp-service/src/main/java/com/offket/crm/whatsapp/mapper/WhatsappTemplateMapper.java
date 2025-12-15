package com.offket.crm.whatsapp.mapper;

import com.offket.crm.whatsapp.dto.WhatsappTemplateDto;
import com.offket.crm.whatsapp.model.WhatsappTemplate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WhatsappTemplateMapper {
    WhatsappTemplateMapper INSTANCE = Mappers.getMapper(WhatsappTemplateMapper.class);

    @Mapping(target = "accountId", ignore = true)
    @Mapping(target = "category", expression = "java(template.getCategory() != null ? template.getCategory().name() : null)")
    @Mapping(target = "status", expression = "java(template.getStatus() != null ? template.getStatus().name() : null)")
    WhatsappTemplateDto toDto(WhatsappTemplate template);

    @Mapping(target = "account", ignore = true)
    @Mapping(target = "category", expression = "java(dto.getCategory() != null ? com.offket.crm.whatsapp.model.WhatsappTemplate.TemplateCategory.valueOf(dto.getCategory()) : null)")
    @Mapping(target = "status", expression = "java(dto.getStatus() != null ? com.offket.crm.whatsapp.model.WhatsappTemplate.TemplateStatus.valueOf(dto.getStatus()) : null)")
    WhatsappTemplate toEntity(WhatsappTemplateDto dto);
}
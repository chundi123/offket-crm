package com.offket.crm.mapper;

import com.offket.crm.model.Lead;
import com.offket.crm.dto.lead.LeadRequest;
import com.offket.crm.dto.lead.LeadResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface LeadMapper {
    
    @Mapping(source = "contact", target = "contact")
    @Mapping(source = "assignedTo", target = "assignedTo")
    @Mapping(source = "aiLeadScore.score", target = "aiScore")
    @Mapping(source = "aiLeadScore.confidence", target = "aiConfidence")
    @Mapping(source = "aiLeadScore.factors", target = "aiFactors")
    @Mapping(source = "aiLeadScore.modelVersion", target = "aiModelVersion")
    LeadResponse toResponse(Lead lead);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "contact", ignore = true)
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "leadCreator", ignore = true)
    @Mapping(target = "aiLeadScore", ignore = true)
    Lead toEntity(LeadRequest leadRequest);
}
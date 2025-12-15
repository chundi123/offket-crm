package com.offket.crm.mapper;

import com.offket.crm.model.Deal;
import com.offket.crm.dto.deal.DealRequest;
import com.offket.crm.dto.deal.DealResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class, LeadMapper.class})
public interface DealMapper {
    
    DealResponse toResponse(Deal deal);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "pipelineStage", ignore = true)
    @Mapping(target = "aiDealProbability", ignore = true)
    @Mapping(target = "contactId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "teamId", ignore = true)
    @Mapping(target = "sharedWith", ignore = true)
    @Mapping(target = "visibility", ignore = true)
    Deal toEntity(DealRequest dealRequest);
}
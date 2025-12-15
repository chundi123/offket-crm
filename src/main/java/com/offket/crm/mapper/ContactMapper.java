package com.offket.crm.mapper;

import com.offket.crm.model.Contact;
import com.offket.crm.dto.contact.ContactRequest;
import com.offket.crm.dto.contact.ContactResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class, LeadMapper.class, DealMapper.class})
public interface ContactMapper {
    
    @Mapping(source = "owner", target = "owner")
    @Mapping(source = "lead", target = "lead")
    @Mapping(source = "deal", target = "deal")
    ContactResponse toResponse(Contact contact);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "deal", ignore = true)
    Contact toEntity(ContactRequest contactRequest);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "deal", ignore = true)
    Contact toEntity(ContactResponse contactResponse);
}
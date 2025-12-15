package com.offket.crm.mapper;

import com.offket.crm.model.User;
import com.offket.crm.dto.user.UserDto;
import com.offket.crm.dto.user.UserSummaryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface UserMapper {
    
    @Mapping(target = "roles", ignore = true)
    UserDto toDto(User user);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "oauthProvider", ignore = true)
    @Mapping(target = "oauthProviderId", ignore = true)
    @Mapping(target = "oauthName", ignore = true)
    @Mapping(target = "oauthPictureUrl", ignore = true)
    User toEntity(UserDto userDto);
    
    UserSummaryDto toSummaryDto(User user);
    
    Set<UserSummaryDto> toSummaryDtoSet(Set<User> users);
}
package com.offket.crm.service;

import com.offket.crm.dto.PageResponse;
import com.offket.crm.dto.user.UpdatePasswordRequest;
import com.offket.crm.dto.user.UserDto;
import com.offket.crm.dto.user.UserSummaryDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    UserDto registerUser(UserDto userDto);
    UserDto getUserById(Long id);
    UserDto getUserByEmail(String email);
    PageResponse<UserSummaryDto> getAllUsers(Pageable pageable);
    PageResponse<UserSummaryDto> searchUsers(String search, Boolean active, Pageable pageable);
    UserDto updateUser(Long id, UserDto userDto);
    UserDto updatePassword(Long id, UpdatePasswordRequest passwordRequest);
    void deleteUser(Long id);
    UserDto activateUser(Long id);
    UserDto deactivateUser(Long id);
    UserDto pauseAdmin(Long id);
    UserDto unpauseAdmin(Long id);
    List<UserSummaryDto> getUsersByRole(String role);
    List<UserSummaryDto> getUsersByAdminId(Long adminId);
    int cleanupAllUsersExceptSuperAdmin();
}
package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.UserUpdateRequest;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.repository.UserGroupRepository;
import com.ntloc.userpermission.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private UserGroupRepository userGroupRepository;
    private PasswordEncoder passwordEncoder;
    private MessageSource messageSource;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userGroupRepository = mock(UserGroupRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(anyString(), any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        userService = new UserService(userRepository, userGroupRepository, passwordEncoder, messageSource);
    }

    @Test
    void toggleActiveRejectsLastActiveAdmin() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        User admin = user(1L, "admin", true, adminGroup);

        when(userRepository.findByIdWithGroups(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE)).thenReturn(1L);

        assertThatThrownBy(() -> userService.toggleActive(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotDisableLastAdmin");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteRejectsLastActiveAdmin() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        User admin = user(1L, "admin", true, adminGroup);

        when(userRepository.findByIdWithGroups(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE)).thenReturn(1L);

        assertThatThrownBy(() -> userService.delete(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotDeleteLastAdmin");

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void updateRejectsRemovingAdminRoleFromLastActiveAdmin() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        UserGroup staffGroup = group(2L, "ROLE_STAFF");
        User admin = user(1L, "admin", true, adminGroup);
        UserUpdateRequest request = new UserUpdateRequest();
        request.setUserId("admin");
        request.setEmail("admin@example.com");
        request.setFullName("Admin User");
        request.setActive(true);
        request.setGroupIds(Set.of(staffGroup.getId()));

        when(userRepository.findByIdWithGroups(1L)).thenReturn(Optional.of(admin));
        when(userGroupRepository.findByGroupCode(AuthPermissionService.ADMIN_ROLE)).thenReturn(Optional.of(adminGroup));
        when(userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE)).thenReturn(1L);

        assertThatThrownBy(() -> userService.update(1L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.lastActiveAdmin");

        verify(userRepository, never()).save(any(User.class));
    }

    private static User user(Long id, String userId, boolean active, UserGroup... groups) {
        User user = new User();
        user.setId(id);
        user.setUserId(userId);
        user.setEmail(userId + "@example.com");
        user.setFullName(userId);
        user.setPassword("encoded");
        user.setActive(active);
        user.setGroups(new HashSet<>(Set.of(groups)));
        return user;
    }

    private static UserGroup group(Long id, String groupCode) {
        UserGroup group = new UserGroup();
        group.setId(id);
        group.setGroupCode(groupCode);
        group.setGroupName(groupCode);
        return group;
    }
}

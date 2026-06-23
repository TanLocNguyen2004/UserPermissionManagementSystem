package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.GroupRequest;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.repository.UserGroupRepository;
import com.ntloc.userpermission.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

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

class GroupServiceTest {

    private UserGroupRepository userGroupRepository;
    private UserRepository userRepository;
    private PermissionService permissionService;
    private MessageSource messageSource;
    private GroupService groupService;

    @BeforeEach
    void setUp() {
        userGroupRepository = mock(UserGroupRepository.class);
        userRepository = mock(UserRepository.class);
        permissionService = mock(PermissionService.class);
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(anyString(), any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        groupService = new GroupService(userGroupRepository, userRepository, permissionService, messageSource);
    }

    @Test
    void deleteRejectsAdminGroup() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);

        when(userGroupRepository.findById(1L)).thenReturn(Optional.of(adminGroup));

        assertThatThrownBy(() -> groupService.delete(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotDeleteAdminGroup");

        verify(userGroupRepository, never()).delete(any(UserGroup.class));
    }

    @Test
    void updateRejectsChangingAdminGroupCode() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        GroupRequest request = new GroupRequest();
        request.setGroupCode("ROLE_MANAGER");
        request.setGroupName("Manager");

        when(userGroupRepository.findById(1L)).thenReturn(Optional.of(adminGroup));

        assertThatThrownBy(() -> groupService.update(1L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotChangeAdminGroupCode");

        verify(userGroupRepository, never()).save(any(UserGroup.class));
    }

    @Test
    void removeMemberRejectsSelfRemovalFromAdminGroup() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        User admin = user(1L, "admin", true, adminGroup);

        when(userGroupRepository.findById(1L)).thenReturn(Optional.of(adminGroup));
        when(userRepository.findByIdWithGroups(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> groupService.removeMember(1L, 1L, "admin"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotRemoveSelfFromAdmin");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void removeMemberRejectsLastActiveAdmin() {
        UserGroup adminGroup = group(1L, AuthPermissionService.ADMIN_ROLE);
        User admin = user(1L, "admin", true, adminGroup);

        when(userGroupRepository.findById(1L)).thenReturn(Optional.of(adminGroup));
        when(userRepository.findByIdWithGroups(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE)).thenReturn(1L);

        assertThatThrownBy(() -> groupService.removeMember(1L, 1L, "other-admin"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("error.cannotRemoveLastAdminMember");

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

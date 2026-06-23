package com.ntloc.userpermission.service;

import com.ntloc.userpermission.entity.GroupPermission;
import com.ntloc.userpermission.entity.Screen;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.repository.GroupPermissionRepository;
import com.ntloc.userpermission.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthPermissionService {

    public static final String ADMIN_ROLE = "ROLE_ADMIN";

    private final UserRepository userRepository;
    private final GroupPermissionRepository groupPermissionRepository;

    @Transactional(readOnly = true)
    public boolean canView(String userId, String screenCode) {
        User user = getActiveUserWithGroups(userId);
        if (user == null) {
            return false;
        }
        Set<Long> groupIds = groupIds(user);
        if (groupIds.isEmpty()) {
            return false;
        }
        return groupPermissionRepository.findByGroup_IdInAndScreen_ScreenCode(groupIds, screenCode).stream()
                .anyMatch(GroupPermission::isCanView);
    }

    @Transactional(readOnly = true)
    public boolean canEdit(String userId, String screenCode) {
        User user = getActiveUserWithGroups(userId);
        if (user == null) {
            return false;
        }
        Set<Long> groupIds = groupIds(user);
        if (groupIds.isEmpty()) {
            return false;
        }
        return groupPermissionRepository.findByGroup_IdInAndScreen_ScreenCode(groupIds, screenCode).stream()
                .anyMatch(GroupPermission::isCanEdit);
    }

    @Transactional(readOnly = true)
    public List<Screen> getAccessibleScreens(String userId) {
        User user = getActiveUserWithGroups(userId);
        if (user == null) {
            return Collections.emptyList();
        }
        Set<Long> groupIds = groupIds(user);
        if (groupIds.isEmpty()) {
            return Collections.emptyList();
        }
        return groupPermissionRepository.findAccessibleScreensByGroupIds(groupIds);
    }

    private User getActiveUserWithGroups(String userId) {
        return userRepository.findByUserIdWithGroups(userId)
                .filter(User::isActive)
                .orElse(null);
    }

    private Set<Long> groupIds(User user) {
        return user.getGroups().stream()
                .map(group -> group.getId())
                .collect(Collectors.toSet());
    }
}

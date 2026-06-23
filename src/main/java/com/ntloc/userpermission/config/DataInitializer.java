package com.ntloc.userpermission.config;

import com.ntloc.userpermission.entity.Screen;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.repository.GroupPermissionRepository;
import com.ntloc.userpermission.repository.ScreenRepository;
import com.ntloc.userpermission.repository.UserGroupRepository;
import com.ntloc.userpermission.repository.UserRepository;
import com.ntloc.userpermission.service.AuthPermissionService;
import com.ntloc.userpermission.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String DEFAULT_ADMIN_USER_ID = "admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@example.com";
    private static final String DEFAULT_ADMIN_FULL_NAME = "Admin User";
    private static final String DEFAULT_ADMIN_PASSWORD = "123456";

    private final UserRepository userRepository;
    private final UserGroupRepository userGroupRepository;
    private final ScreenRepository screenRepository;
    private final GroupPermissionRepository groupPermissionRepository;
    private final PermissionService permissionService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (hasExistingBusinessData()) {
            UserGroup admin = seedGroup(AuthPermissionService.ADMIN_ROLE, "Admin", "Quản trị hệ thống");
            permissionService.ensureAllCombinations();
            ensureAdminAccess(admin);
            return;
        }

        UserGroup hr = seedGroup("ROLE_HR", "HR", "Nhóm nhân sự");
        UserGroup manager = seedGroup("ROLE_MANAGER", "Manager", "Nhóm quản lý");
        UserGroup admin = seedGroup(AuthPermissionService.ADMIN_ROLE, "Admin", "Quản trị hệ thống");

        seedScreen("SCREEN_A", "Màn hình A", "Màn hình kiểm thử quyền A");
        seedScreen("SCREEN_B", "Màn hình B", "Màn hình kiểm thử quyền B");
        seedScreen("SCREEN_C", "Màn hình C", "Màn hình kiểm thử quyền C");

        seedUser(DEFAULT_ADMIN_USER_ID, DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_FULL_NAME, DEFAULT_ADMIN_PASSWORD, admin);
        seedUser("hr01", "hr01@example.com", "HR User", "123456", hr);
        seedUser("manager01", "manager01@example.com", "Manager User", "123456", manager);

        boolean seedDefaultPermissions = groupPermissionRepository.count() == 0;
        permissionService.ensureAllCombinations();
        if (seedDefaultPermissions) {
            seedDefaultPermissions();
        }
        ensureAdminAccess(admin);
    }

    private boolean hasExistingBusinessData() {
        return userRepository.count() > 0
                || userGroupRepository.count() > 0
                || screenRepository.count() > 0
                || groupPermissionRepository.count() > 0;
    }

    private UserGroup seedGroup(String code, String name, String description) {
        return userGroupRepository.findByGroupCode(code)
                .orElseGet(() -> userGroupRepository.save(UserGroup.builder()
                        .groupCode(code)
                        .groupName(name)
                        .description(description)
                        .build()));
    }

    private Screen seedScreen(String code, String name, String description) {
        return screenRepository.findByScreenCode(code)
                .orElseGet(() -> screenRepository.save(Screen.builder()
                        .screenCode(code)
                        .screenName(name)
                        .description(description)
                        .build()));
    }

    private User seedUser(String userId, String email, String fullName, String password, UserGroup group) {
        User user = userRepository.findByUserIdWithGroups(userId)
                .orElseGet(() -> userRepository.save(User.builder()
                        .userId(userId)
                        .email(email)
                        .fullName(fullName)
                        .password(passwordEncoder.encode(password))
                        .active(true)
                        .build()));
        if (user.getGroups().stream().noneMatch(existing -> existing.getId().equals(group.getId()))) {
            user.getGroups().add(group);
            userRepository.save(user);
        }
        return user;
    }

    private void ensureAdminAccess(UserGroup adminGroup) {
        if (userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE) > 0) {
            return;
        }

        User admin = userRepository.findByUserIdWithGroups(DEFAULT_ADMIN_USER_ID)
                .orElseGet(() -> User.builder()
                        .userId(DEFAULT_ADMIN_USER_ID)
                        .email(DEFAULT_ADMIN_EMAIL)
                        .fullName(DEFAULT_ADMIN_FULL_NAME)
                        .build());

        admin.setPassword(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD));
        admin.setActive(true);
        if (admin.getGroups().stream().noneMatch(group -> group.getId().equals(adminGroup.getId()))) {
            admin.getGroups().add(adminGroup);
        }
        userRepository.save(admin);
    }

    private void seedDefaultPermissions() {
        permissionService.setPermission("ROLE_HR", "SCREEN_A", true, false);
        permissionService.setPermission("ROLE_HR", "SCREEN_B", true, false);
        permissionService.setPermission("ROLE_HR", "SCREEN_C", false, false);

        permissionService.setPermission("ROLE_MANAGER", "SCREEN_A", true, true);
        permissionService.setPermission("ROLE_MANAGER", "SCREEN_B", true, false);
        permissionService.setPermission("ROLE_MANAGER", "SCREEN_C", true, true);

        permissionService.setPermission("ROLE_ADMIN", "SCREEN_A", true, true);
        permissionService.setPermission("ROLE_ADMIN", "SCREEN_B", true, true);
        permissionService.setPermission("ROLE_ADMIN", "SCREEN_C", true, true);
    }
}

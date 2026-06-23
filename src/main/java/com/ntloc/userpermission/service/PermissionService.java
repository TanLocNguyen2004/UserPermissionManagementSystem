package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.PermissionUpdateRequest;
import com.ntloc.userpermission.entity.GroupPermission;
import com.ntloc.userpermission.entity.GroupPermissionId;
import com.ntloc.userpermission.entity.Screen;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.repository.GroupPermissionRepository;
import com.ntloc.userpermission.repository.ScreenRepository;
import com.ntloc.userpermission.repository.UserGroupRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final UserGroupRepository userGroupRepository;
    private final ScreenRepository screenRepository;
    private final GroupPermissionRepository groupPermissionRepository;

    @Transactional
    public void ensureAllCombinations() {
        List<UserGroup> groups = userGroupRepository.findAllByOrderByGroupCodeAsc();
        List<Screen> screens = screenRepository.findAllByOrderByScreenCodeAsc();
        for (UserGroup group : groups) {
            for (Screen screen : screens) {
                ensurePermission(group, screen, false, false);
            }
        }
    }

    @Transactional
    public void ensurePermissionsForGroup(UserGroup group) {
        screenRepository.findAllByOrderByScreenCodeAsc()
                .forEach(screen -> ensurePermission(group, screen, false, false));
    }

    @Transactional
    public void ensurePermissionsForScreen(Screen screen) {
        userGroupRepository.findAllByOrderByGroupCodeAsc()
                .forEach(group -> ensurePermission(group, screen, false, false));
    }

    @Transactional
    public PermissionUpdateRequest buildUpdateRequest() {
        ensureAllCombinations();
        List<UserGroup> groups = userGroupRepository.findAllByOrderByGroupCodeAsc();
        List<Screen> screens = screenRepository.findAllByOrderByScreenCodeAsc();
        Map<GroupPermissionId, GroupPermission> permissionMap = new HashMap<>();
        groupPermissionRepository.findAll()
                .forEach(permission -> permissionMap.put(permission.getId(), permission));

        PermissionUpdateRequest request = new PermissionUpdateRequest();
        for (UserGroup group : groups) {
            for (Screen screen : screens) {
                GroupPermission permission = permissionMap.get(new GroupPermissionId(group.getId(), screen.getId()));
                request.getPermissions().add(new PermissionUpdateRequest.PermissionCell(
                        group.getId(),
                        screen.getId(),
                        permission != null && permission.isCanView(),
                        permission != null && permission.isCanEdit()
                ));
            }
        }
        return request;
    }

    @Transactional
    public void updatePermissions(PermissionUpdateRequest request) {
        for (PermissionUpdateRequest.PermissionCell cell : request.getPermissions()) {
            UserGroup group = userGroupRepository.findById(cell.getGroupId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhóm"));
            Screen screen = screenRepository.findById(cell.getScreenId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy màn hình"));
            boolean canView = cell.isCanView() || cell.isCanEdit();
            GroupPermission permission = ensurePermission(group, screen, canView, cell.isCanEdit());
            permission.setCanView(canView);
            permission.setCanEdit(cell.isCanEdit());
            groupPermissionRepository.save(permission);
        }
    }

    @Transactional
    public void setPermission(String groupCode, String screenCode, boolean canView, boolean canEdit) {
        UserGroup group = userGroupRepository.findByGroupCode(groupCode)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhóm " + groupCode));
        Screen screen = screenRepository.findByScreenCode(screenCode)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy màn hình " + screenCode));
        GroupPermission permission = ensurePermission(group, screen, canView, canEdit);
        permission.setCanView(canView || canEdit);
        permission.setCanEdit(canEdit);
        groupPermissionRepository.save(permission);
    }

    private GroupPermission ensurePermission(UserGroup group, Screen screen, boolean canView, boolean canEdit) {
        return groupPermissionRepository.findByGroup_IdAndScreen_Id(group.getId(), screen.getId())
                .orElseGet(() -> groupPermissionRepository.save(new GroupPermission(group, screen, canView, canEdit)));
    }
}

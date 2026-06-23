package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.GroupRequest;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.repository.UserGroupRepository;
import com.ntloc.userpermission.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final UserGroupRepository userGroupRepository;
    private final UserRepository userRepository;
    private final PermissionService permissionService;
    private final MessageSource messageSource;

    private String msg(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, locale);
    }

    @Transactional(readOnly = true)
    public List<UserGroup> findAll(String keyword) {
        return userGroupRepository.search(normalizeKeyword(keyword));
    }

    @Transactional(readOnly = true)
    public List<UserGroup> findAll() {
        return userGroupRepository.findAllByOrderByGroupCodeAsc();
    }

    @Transactional(readOnly = true)
    public UserGroup getById(Long id) {
        return userGroupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(msg("error.group.notFound")));
    }

    @Transactional(readOnly = true)
    public GroupRequest toRequest(Long id) {
        UserGroup group = getById(id);
        GroupRequest request = new GroupRequest();
        request.setGroupCode(group.getGroupCode());
        request.setGroupName(group.getGroupName());
        request.setDescription(group.getDescription());
        return request;
    }

    @Transactional
    public void create(GroupRequest request) {
        UserGroup group = UserGroup.builder()
                .groupCode(request.getGroupCode())
                .groupName(request.getGroupName())
                .description(request.getDescription())
                .build();
        UserGroup saved = userGroupRepository.save(group);
        permissionService.ensurePermissionsForGroup(saved);
    }

    @Transactional
    public void update(Long id, GroupRequest request) {
        UserGroup group = getById(id);
        ensureAdminGroupCodeNotChanged(group, request.getGroupCode());
        group.setGroupCode(request.getGroupCode());
        group.setGroupName(request.getGroupName());
        group.setDescription(request.getDescription());
        userGroupRepository.save(group);
    }

    @Transactional
    public void delete(Long id) {
        UserGroup group = getById(id);
        ensureNotAdminGroup(group, msg("error.cannotDeleteAdminGroup"));
        userGroupRepository.delete(group);
    }

    @Transactional(readOnly = true)
    public List<User> getMembers(Long groupId) {
        return userRepository.findByGroups_IdOrderByUserIdAsc(groupId);
    }

    @Transactional(readOnly = true)
    public List<User> getAvailableUsers(Long groupId) {
        Set<Long> memberIds = getMembers(groupId).stream()
                .map(User::getId)
                .collect(Collectors.toSet());
        return userRepository.search(null).stream()
                .filter(user -> !memberIds.contains(user.getId()))
                .sorted(Comparator.comparing(User::getUserId))
                .toList();
    }

    @Transactional
    public void addMember(Long groupId, Long userId) {
        UserGroup group = getById(groupId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        messageSource.getMessage("error.user.notFound", null, LocaleContextHolder.getLocale())));
        user.getGroups().add(group);
        userRepository.save(user);
    }

    @Transactional
    public void removeMember(Long groupId, Long userId, String currentUserId) {
        UserGroup group = getById(groupId);
        User user = userRepository.findByIdWithGroups(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        messageSource.getMessage("error.user.notFound", null, LocaleContextHolder.getLocale())));
        boolean isMember = user.getGroups().stream()
                .anyMatch(existingGroup -> existingGroup.getId().equals(groupId));
        if (isMember && isAdminGroup(group)) {
            ensureNotSelfAdminRemoval(user, currentUserId);
            ensureRemovingMemberKeepsActiveAdmin(user);
        }
        user.getGroups().removeIf(existingGroup -> existingGroup.getId().equals(groupId));
        userRepository.save(user);
    }

    public void validateCreate(GroupRequest request, BindingResult bindingResult) {
        if (userGroupRepository.existsByGroupCode(request.getGroupCode())) {
            bindingResult.rejectValue("groupCode", "groupCode.exists",
                    messageSource.getMessage("group.code.exists", null, "Mã nhóm đã tồn tại", LocaleContextHolder.getLocale()));
        }
    }

    public void validateUpdate(Long id, GroupRequest request, BindingResult bindingResult) {
        if (userGroupRepository.existsByGroupCodeAndIdNot(request.getGroupCode(), id)) {
            bindingResult.rejectValue("groupCode", "groupCode.exists",
                    messageSource.getMessage("group.code.exists", null, "Mã nhóm đã tồn tại", LocaleContextHolder.getLocale()));
        }
        UserGroup group = getById(id);
        if (isAdminGroup(group) && !AuthPermissionService.ADMIN_ROLE.equals(request.getGroupCode())) {
            bindingResult.rejectValue("groupCode", "groupCode.systemAdmin", msg("error.cannotChangeAdminGroupCode"));
        }
    }

    private void ensureAdminGroupCodeNotChanged(UserGroup group, String nextGroupCode) {
        if (isAdminGroup(group) && !AuthPermissionService.ADMIN_ROLE.equals(nextGroupCode)) {
            throw new BusinessRuleException(msg("error.cannotChangeAdminGroupCode"));
        }
    }

    private void ensureNotAdminGroup(UserGroup group, String message) {
        if (isAdminGroup(group)) {
            throw new BusinessRuleException(message);
        }
    }

    private void ensureNotSelfAdminRemoval(User user, String currentUserId) {
        if (user.getUserId().equals(currentUserId)) {
            throw new BusinessRuleException(msg("error.cannotRemoveSelfFromAdmin"));
        }
    }

    private void ensureRemovingMemberKeepsActiveAdmin(User user) {
        if (user.isActive() && userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE) <= 1) {
            throw new BusinessRuleException(msg("error.cannotRemoveLastAdminMember"));
        }
    }

    private boolean isAdminGroup(UserGroup group) {
        return AuthPermissionService.ADMIN_ROLE.equals(group.getGroupCode());
    }

    private String normalizeKeyword(String keyword) {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}

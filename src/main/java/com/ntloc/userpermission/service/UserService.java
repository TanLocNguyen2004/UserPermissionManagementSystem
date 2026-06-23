package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.ChangePasswordRequest;
import com.ntloc.userpermission.dto.UserCreateRequest;
import com.ntloc.userpermission.dto.UserUpdateRequest;
import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.entity.UserGroup;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.repository.UserGroupRepository;
import com.ntloc.userpermission.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserGroupRepository userGroupRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    private String msg(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, locale);
    }

    @Transactional(readOnly = true)
    public List<User> findAll(String keyword) {
        return userRepository.search(normalizeKeyword(keyword));
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(msg("error.user.notFound")));
    }

    @Transactional(readOnly = true)
    public User getByUserId(String userId) {
        return userRepository.findByUserIdWithGroups(userId)
                .orElseThrow(() -> new EntityNotFoundException(msg("error.user.notFound")));
    }

    @Transactional(readOnly = true)
    public boolean isCurrentUser(Long id, String currentUserId) {
        return getById(id).getUserId().equals(currentUserId);
    }

    @Transactional(readOnly = true)
    public UserUpdateRequest toUpdateRequest(Long id) {
        User user = getById(id);
        UserUpdateRequest request = new UserUpdateRequest();
        request.setUserId(user.getUserId());
        request.setEmail(user.getEmail());
        request.setFullName(user.getFullName());
        request.setActive(user.isActive());
        user.getGroups().forEach(group -> request.getGroupIds().add(group.getId()));
        return request;
    }

    @Transactional
    public void create(UserCreateRequest request) {
        User user = User.builder()
                .userId(request.getUserId())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .active(request.isActive())
                .groups(loadGroups(request.getGroupIds()))
                .build();
        userRepository.save(user);
    }

    @Transactional
    public void update(Long id, UserUpdateRequest request) {
        User user = getByIdWithGroups(id);
        ensureUpdateKeepsActiveAdmin(user, request);
        user.setUserId(request.getUserId());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setActive(request.isActive());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.getGroups().clear();
        user.getGroups().addAll(loadGroups(request.getGroupIds()));
        userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = getByIdWithGroups(id);
        ensureNotLastActiveAdmin(user, msg("error.cannotDeleteLastAdmin"));
        userRepository.delete(user);
    }

    @Transactional
    public void toggleActive(Long id) {
        User user = getByIdWithGroups(id);
        if (user.isActive()) {
            ensureNotLastActiveAdmin(user, msg("error.cannotDisableLastAdmin"));
        }
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    @Transactional
    public boolean changePassword(String userId, ChangePasswordRequest request, BindingResult bindingResult) {
        User user = getByUserId(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            bindingResult.rejectValue("currentPassword", "password.current.invalid",
                    messageSource.getMessage("password.current.invalid",
                            null, "Mật khẩu hiện tại không đúng", LocaleContextHolder.getLocale()));
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.confirm.mismatch",
                    messageSource.getMessage("password.confirm.mismatch",
                            null, "Xác nhận mật khẩu không khớp", LocaleContextHolder.getLocale()));
        }
        if (bindingResult.hasErrors()) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return true;
    }

    public void validateCreate(UserCreateRequest request, BindingResult bindingResult) {
        if (userRepository.existsByUserId(request.getUserId())) {
            bindingResult.rejectValue("userId", "userId.exists",
                    messageSource.getMessage("user.userId.exists", null, "User ID đã tồn tại", LocaleContextHolder.getLocale()));
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            bindingResult.rejectValue("email", "email.exists",
                    messageSource.getMessage("user.email.exists", null, "Email đã tồn tại", LocaleContextHolder.getLocale()));
        }
    }

    public void validateUpdate(Long id, UserUpdateRequest request, BindingResult bindingResult) {
        if (userRepository.existsByUserIdAndIdNot(request.getUserId(), id)) {
            bindingResult.rejectValue("userId", "userId.exists",
                    messageSource.getMessage("user.userId.exists", null, "User ID đã tồn tại", LocaleContextHolder.getLocale()));
        }
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            bindingResult.rejectValue("email", "email.exists",
                    messageSource.getMessage("user.email.exists", null, "Email đã tồn tại", LocaleContextHolder.getLocale()));
        }
        if (StringUtils.hasText(request.getPassword()) && request.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "password.tooShort",
                    messageSource.getMessage("user.password.tooShort", null, "Mật khẩu phải có ít nhất 6 ký tự", LocaleContextHolder.getLocale()));
        }
        validateUpdateKeepsActiveAdmin(id, request, bindingResult);
    }

    public void validateSelfUpdate(Long id,
                                   UserUpdateRequest request,
                                   String currentUserId,
                                   BindingResult bindingResult) {
        User currentUser = getByIdWithGroups(id);
        if (!currentUser.getUserId().equals(currentUserId)) {
            return;
        }
        if (!request.getUserId().equals(currentUserId)) {
            bindingResult.rejectValue("userId", "userId.selfChange",
                    messageSource.getMessage("user.error.selfChangeUserId", null,
                            "Không thể tự đổi User ID của tài khoản đang đăng nhập", LocaleContextHolder.getLocale()));
        }
        if (!request.isActive()) {
            bindingResult.rejectValue("active", "active.selfDisable",
                    messageSource.getMessage("user.error.selfDisableActive", null,
                            "Không thể tự tắt active tài khoản đang đăng nhập", LocaleContextHolder.getLocale()));
        }
        userGroupRepository.findByGroupCode(AuthPermissionService.ADMIN_ROLE)
                .filter(adminGroup -> !containsGroupId(request.getGroupIds(), adminGroup.getId()))
                .ifPresent(adminGroup -> bindingResult.rejectValue(
                        "groupIds",
                        "groupIds.selfRemoveAdmin",
                        messageSource.getMessage("error.cannotRemoveSelfFromAdmin", null,
                                "Không thể tự gỡ ROLE_ADMIN khỏi tài khoản đang đăng nhập", LocaleContextHolder.getLocale())
                ));
    }

    private User getByIdWithGroups(Long id) {
        return userRepository.findByIdWithGroups(id)
                .orElseThrow(() -> new EntityNotFoundException(msg("error.user.notFound")));
    }

    private void validateUpdateKeepsActiveAdmin(Long id,
                                                UserUpdateRequest request,
                                                BindingResult bindingResult) {
        User user = getByIdWithGroups(id);
        if (!wouldRemoveLastActiveAdmin(user, request.isActive(), request.getGroupIds())) {
            return;
        }
        String lastAdminMsg = msg("error.lastActiveAdmin");
        if (!request.isActive()) {
            bindingResult.rejectValue("active", "active.lastAdmin", lastAdminMsg);
            return;
        }
        bindingResult.rejectValue("groupIds", "groupIds.lastAdmin", lastAdminMsg);
    }

    private void ensureUpdateKeepsActiveAdmin(User user, UserUpdateRequest request) {
        if (wouldRemoveLastActiveAdmin(user, request.isActive(), request.getGroupIds())) {
            throw new BusinessRuleException(msg("error.lastActiveAdmin"));
        }
    }

    private void ensureNotLastActiveAdmin(User user, String message) {
        if (isActiveAdmin(user) && countActiveAdmins() <= 1) {
            throw new BusinessRuleException(message);
        }
    }

    private boolean wouldRemoveLastActiveAdmin(User user, boolean nextActive, Set<Long> nextGroupIds) {
        if (!isActiveAdmin(user)) {
            return false;
        }
        boolean nextHasAdminRole = userGroupRepository.findByGroupCode(AuthPermissionService.ADMIN_ROLE)
                .map(adminGroup -> containsGroupId(nextGroupIds, adminGroup.getId()))
                .orElse(false);
        return (!nextActive || !nextHasAdminRole) && countActiveAdmins() <= 1;
    }

    private boolean isActiveAdmin(User user) {
        return user.isActive() && user.hasGroup(AuthPermissionService.ADMIN_ROLE);
    }

    private long countActiveAdmins() {
        return userRepository.countActiveUsersByGroupCode(AuthPermissionService.ADMIN_ROLE);
    }

    private boolean containsGroupId(Set<Long> groupIds, Long groupId) {
        return groupIds != null && groupIds.contains(groupId);
    }

    private Set<UserGroup> loadGroups(Set<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(userGroupRepository.findAllById(groupIds));
    }

    private String normalizeKeyword(String keyword) {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}

package com.ntloc.userpermission.exception;

import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.service.AuthPermissionService;
import com.ntloc.userpermission.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final UserService userService;
    private final AuthPermissionService authPermissionService;

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(EntityNotFoundException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException exception, Model model) {
        addCommonAttributes(model);
        model.addAttribute("message", exception.getMessage());
        return "error/403";
    }

    private void addCommonAttributes(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }
        User currentUser = userService.getByUserId(authentication.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("menuScreens", authPermissionService.getAccessibleScreens(authentication.getName()));
        model.addAttribute("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(authority -> AuthPermissionService.ADMIN_ROLE.equals(authority.getAuthority())));
    }
}

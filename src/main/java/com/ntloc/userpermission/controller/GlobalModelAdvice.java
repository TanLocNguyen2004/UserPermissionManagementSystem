package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.entity.User;
import com.ntloc.userpermission.service.AuthPermissionService;
import com.ntloc.userpermission.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final UserService userService;
    private final AuthPermissionService authPermissionService;

    @ModelAttribute
    public void addCommonAttributes(Model model, Authentication authentication) {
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

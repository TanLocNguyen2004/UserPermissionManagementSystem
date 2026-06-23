package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.service.AuthPermissionService;
import com.ntloc.userpermission.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final AuthPermissionService authPermissionService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("user", userService.getByUserId(authentication.getName()));
        model.addAttribute("accessibleScreens", authPermissionService.getAccessibleScreens(authentication.getName()));
        return "dashboard/index";
    }
}

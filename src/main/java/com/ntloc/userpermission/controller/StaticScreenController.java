package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.entity.Screen;
import com.ntloc.userpermission.service.AuthPermissionService;
import com.ntloc.userpermission.service.ScreenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class StaticScreenController {

    private final ScreenService screenService;
    private final AuthPermissionService authPermissionService;

    @GetMapping("/screen/{slug}")
    public String screenDetail(@PathVariable String slug, Authentication authentication, Model model) {
        Screen screen = screenService.getBySlug(slug);
        if (!authPermissionService.canView(authentication.getName(), screen.getScreenCode())) {
            throw new AccessDeniedException("Bạn không có quyền xem " + screen.getScreenName());
        }
        model.addAttribute("screen", screen);
        model.addAttribute("canEdit", authPermissionService.canEdit(authentication.getName(), screen.getScreenCode()));
        return "screens/screen-detail";
    }
}

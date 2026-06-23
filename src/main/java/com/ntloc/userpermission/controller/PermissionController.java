package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.dto.PermissionUpdateRequest;
import com.ntloc.userpermission.service.GroupService;
import com.ntloc.userpermission.service.PermissionService;
import com.ntloc.userpermission.service.ScreenService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final GroupService groupService;
    private final ScreenService screenService;
    private final MessageSource messageSource;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("groups", groupService.findAll());
        model.addAttribute("screens", screenService.findAll());
        model.addAttribute("permissionRequest", permissionService.buildUpdateRequest());
        return "admin/permissions/index";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute("permissionRequest") PermissionUpdateRequest request,
                         RedirectAttributes redirectAttributes) {
        permissionService.updatePermissions(request);
        redirectAttributes.addFlashAttribute("success",
                messageSource.getMessage("permission.success.updated", null, LocaleContextHolder.getLocale()));
        return "redirect:/admin/permissions";
    }
}

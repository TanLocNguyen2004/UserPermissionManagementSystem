package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.dto.UserCreateRequest;
import com.ntloc.userpermission.dto.UserUpdateRequest;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.service.GroupService;
import com.ntloc.userpermission.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final GroupService groupService;
    private final MessageSource messageSource;

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    @GetMapping
    public String index(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("users", userService.findAll(keyword));
        model.addAttribute("keyword", keyword);
        return "admin/users/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("userRequest", new UserCreateRequest());
        prepareForm(model, "create", "/admin/users/create");
        return "admin/users/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("userRequest") UserCreateRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        userService.validateCreate(request, bindingResult);
        if (bindingResult.hasErrors()) {
            prepareForm(model, "create", "/admin/users/create");
            return "admin/users/form";
        }
        userService.create(request);
        redirectAttributes.addFlashAttribute("success", msg("user.success.created"));
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("userRequest", userService.toUpdateRequest(id));
        model.addAttribute("userId", id);
        prepareForm(model, "edit", "/admin/users/" + id + "/edit");
        return "admin/users/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
            @Valid @ModelAttribute("userRequest") UserUpdateRequest request,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        userService.validateUpdate(id, request, bindingResult);
        userService.validateSelfUpdate(id, request, authentication.getName(), bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            prepareForm(model, "edit", "/admin/users/" + id + "/edit");
            return "admin/users/form";
        }
        try {
            userService.update(id, request);
        } catch (BusinessRuleException exception) {
            bindingResult.reject("user.update.denied", exception.getMessage());
            model.addAttribute("userId", id);
            prepareForm(model, "edit", "/admin/users/" + id + "/edit");
            return "admin/users/form";
        }
        redirectAttributes.addFlashAttribute("success", msg("user.success.updated"));
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (userService.isCurrentUser(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", msg("user.error.selfDelete"));
            return "redirect:/admin/users";
        }
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("success", msg("user.success.deleted"));
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-active")
    public String toggleActive(@PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (userService.isCurrentUser(id, authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", msg("user.error.selfDisable"));
            return "redirect:/admin/users";
        }
        try {
            userService.toggleActive(id);
            redirectAttributes.addFlashAttribute("success", msg("user.success.toggled"));
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void prepareForm(Model model, String mode, String actionUrl) {
        model.addAttribute("mode", mode);
        model.addAttribute("actionUrl", actionUrl);
        model.addAttribute("allGroups", groupService.findAll());
    }
}

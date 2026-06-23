package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.dto.GroupRequest;
import com.ntloc.userpermission.exception.BusinessRuleException;
import com.ntloc.userpermission.service.GroupService;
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
@RequestMapping("/admin/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;
    private final MessageSource messageSource;

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    @GetMapping
    public String index(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("groups", groupService.findAll(keyword));
        model.addAttribute("keyword", keyword);
        return "admin/groups/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("groupRequest", new GroupRequest());
        prepareForm(model, "create", "/admin/groups/create");
        return "admin/groups/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("groupRequest") GroupRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        groupService.validateCreate(request, bindingResult);
        if (bindingResult.hasErrors()) {
            prepareForm(model, "create", "/admin/groups/create");
            return "admin/groups/form";
        }
        groupService.create(request);
        redirectAttributes.addFlashAttribute("success", msg("group.success.created"));
        return "redirect:/admin/groups";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("groupRequest", groupService.toRequest(id));
        model.addAttribute("groupId", id);
        prepareForm(model, "edit", "/admin/groups/" + id + "/edit");
        return "admin/groups/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("groupRequest") GroupRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        groupService.validateUpdate(id, request, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("groupId", id);
            prepareForm(model, "edit", "/admin/groups/" + id + "/edit");
            return "admin/groups/form";
        }
        groupService.update(id, request);
        redirectAttributes.addFlashAttribute("success", msg("group.success.updated"));
        return "redirect:/admin/groups";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            groupService.delete(id);
            redirectAttributes.addFlashAttribute("success", msg("group.success.deleted"));
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/groups";
    }

    @GetMapping("/{id}/members")
    public String members(@PathVariable Long id, Model model) {
        model.addAttribute("group", groupService.getById(id));
        model.addAttribute("members", groupService.getMembers(id));
        model.addAttribute("availableUsers", groupService.getAvailableUsers(id));
        return "admin/groups/members";
    }

    @PostMapping("/{id}/members/add")
    public String addMember(@PathVariable Long id,
                            @RequestParam Long userId,
                            RedirectAttributes redirectAttributes) {
        groupService.addMember(id, userId);
        redirectAttributes.addFlashAttribute("success", msg("group.success.memberAdded"));
        return "redirect:/admin/groups/" + id + "/members";
    }

    @PostMapping("/{id}/members/{userId}/remove")
    public String removeMember(@PathVariable Long id,
                               @PathVariable Long userId,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            groupService.removeMember(id, userId, authentication.getName());
            redirectAttributes.addFlashAttribute("success", msg("group.success.memberRemoved"));
        } catch (BusinessRuleException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/groups/" + id + "/members";
    }

    private void prepareForm(Model model, String mode, String actionUrl) {
        model.addAttribute("mode", mode);
        model.addAttribute("actionUrl", actionUrl);
    }
}

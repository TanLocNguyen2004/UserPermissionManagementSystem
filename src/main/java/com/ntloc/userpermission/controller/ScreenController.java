package com.ntloc.userpermission.controller;

import com.ntloc.userpermission.dto.ScreenRequest;
import com.ntloc.userpermission.service.ScreenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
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
@RequestMapping("/admin/screens")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenService screenService;
    private final MessageSource messageSource;

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    @GetMapping
    public String index(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("screens", screenService.findAll(keyword));
        model.addAttribute("keyword", keyword);
        return "admin/screens/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("screenRequest", new ScreenRequest());
        prepareForm(model, "create", "/admin/screens/create");
        return "admin/screens/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("screenRequest") ScreenRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        screenService.validateCreate(request, bindingResult);
        if (bindingResult.hasErrors()) {
            prepareForm(model, "create", "/admin/screens/create");
            return "admin/screens/form";
        }
        screenService.create(request);
        redirectAttributes.addFlashAttribute("success", msg("screen.success.created"));
        return "redirect:/admin/screens";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("screenRequest", screenService.toRequest(id));
        model.addAttribute("screenId", id);
        prepareForm(model, "edit", "/admin/screens/" + id + "/edit");
        return "admin/screens/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("screenRequest") ScreenRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        screenService.validateUpdate(id, request, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("screenId", id);
            prepareForm(model, "edit", "/admin/screens/" + id + "/edit");
            return "admin/screens/form";
        }
        screenService.update(id, request);
        redirectAttributes.addFlashAttribute("success", msg("screen.success.updated"));
        return "redirect:/admin/screens";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        screenService.delete(id);
        redirectAttributes.addFlashAttribute("success", msg("screen.success.deleted"));
        return "redirect:/admin/screens";
    }

    private void prepareForm(Model model, String mode, String actionUrl) {
        model.addAttribute("mode", mode);
        model.addAttribute("actionUrl", actionUrl);
    }
}

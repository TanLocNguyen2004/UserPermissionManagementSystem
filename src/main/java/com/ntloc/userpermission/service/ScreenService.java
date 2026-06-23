package com.ntloc.userpermission.service;

import com.ntloc.userpermission.dto.ScreenRequest;
import com.ntloc.userpermission.entity.Screen;
import com.ntloc.userpermission.helper.SlugHelper;
import com.ntloc.userpermission.repository.ScreenRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final PermissionService permissionService;
    private final SlugHelper slugHelper;
    private final MessageSource messageSource;

    private String msg(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, locale);
    }

    @Transactional(readOnly = true)
    public List<Screen> findAll(String keyword) {
        return screenRepository.search(normalizeKeyword(keyword));
    }

    @Transactional(readOnly = true)
    public List<Screen> findAll() {
        return screenRepository.findAllByOrderByScreenCodeAsc();
    }

    @Transactional(readOnly = true)
    public Screen getById(Long id) {
        return screenRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(msg("error.screen.notFound")));
    }

    @Transactional(readOnly = true)
    public Screen getBySlug(String slug) {
        String screenCode = slugHelper.slugToScreenCode(slug);
        return screenRepository.findByScreenCode(screenCode)
                .or(() -> screenRepository.findAllByOrderByScreenCodeAsc().stream()
                        .filter(screen -> slugHelper.screenCodeToSlug(screen.getScreenCode()).equals(slug))
                        .findFirst())
                .orElseThrow(() -> new EntityNotFoundException(msg("error.screen.notFound")));
    }

    @Transactional(readOnly = true)
    public ScreenRequest toRequest(Long id) {
        Screen screen = getById(id);
        ScreenRequest request = new ScreenRequest();
        request.setScreenCode(screen.getScreenCode());
        request.setScreenName(screen.getScreenName());
        request.setDescription(screen.getDescription());
        return request;
    }

    @Transactional
    public void create(ScreenRequest request) {
        Screen screen = Screen.builder()
                .screenCode(request.getScreenCode())
                .screenName(request.getScreenName())
                .description(request.getDescription())
                .build();
        Screen saved = screenRepository.save(screen);
        permissionService.ensurePermissionsForScreen(saved);
    }

    @Transactional
    public void update(Long id, ScreenRequest request) {
        Screen screen = getById(id);
        screen.setScreenCode(request.getScreenCode());
        screen.setScreenName(request.getScreenName());
        screen.setDescription(request.getDescription());
        screenRepository.save(screen);
    }

    @Transactional
    public void delete(Long id) {
        screenRepository.delete(getById(id));
    }

    public void validateCreate(ScreenRequest request, BindingResult bindingResult) {
        if (screenRepository.existsByScreenCode(request.getScreenCode())) {
            bindingResult.rejectValue("screenCode", "screenCode.exists",
                    messageSource.getMessage("screen.code.exists", null, "Mã màn hình đã tồn tại", LocaleContextHolder.getLocale()));
        }
    }

    public void validateUpdate(Long id, ScreenRequest request, BindingResult bindingResult) {
        if (screenRepository.existsByScreenCodeAndIdNot(request.getScreenCode(), id)) {
            bindingResult.rejectValue("screenCode", "screenCode.exists",
                    messageSource.getMessage("screen.code.exists", null, "Mã màn hình đã tồn tại", LocaleContextHolder.getLocale()));
        }
    }

    private String normalizeKeyword(String keyword) {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }
}

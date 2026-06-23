package com.ntloc.userpermission.helper;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

@Component
public class SlugHelper {

    public String toSlug(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        String normalized = input
                .replace('Đ', 'D')
                .replace('đ', 'd')
                .replace('_', '-');
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    public String screenCodeToSlug(String screenCode) {
        return toSlug(screenCode);
    }

    public String slugToScreenCode(String slug) {
        if (slug == null || slug.isBlank()) {
            return "";
        }
        return slug.trim().replace('-', '_').toUpperCase(Locale.ROOT);
    }
}

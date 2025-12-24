package com.ie23s.telegram.botrunner.services;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LangService {

    private final MessageSource messageSource;

    public LangService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String t(String lang, String key) {
        return t(lang, key, (Object[]) null);
    }

    public String t(String lang, String key, Object... args) {
        Locale locale = (lang == null || lang.isBlank())
                ? Locale.getDefault()
                : Locale.forLanguageTag(lang.trim());
        return messageSource.getMessage(key, args, locale);
    }
}

package com.voyara.travel.web;

import com.voyara.travel.service.NotificationService;
import com.voyara.travel.service.SettingsService;
import com.voyara.travel.service.UserService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

/** Exposes site settings, current year and notification count to every template. */
@ControllerAdvice
public class GlobalAdvice {

    private final SettingsService settings;
    private final UserService users;
    private final NotificationService notifications;

    public GlobalAdvice(SettingsService settings, UserService users, NotificationService notifications) {
        this.settings = settings;
        this.users = users;
        this.notifications = notifications;
    }

    @ModelAttribute("site")
    public Map<String, String> siteSettings() {
        return settings.all();
    }

    @ModelAttribute("today")
    public LocalDate today() {
        return LocalDate.now();
    }

    @ModelAttribute("unreadNotifications")
    public int unreadNotifications(Principal principal) {
        if (principal == null) {
            return 0;
        }
        com.voyara.travel.entity.User user = users.byEmail(principal.getName());
        return user == null ? 0 : (int) notifications.unreadCount(user);
    }

    /** Create the session early (flash messages rely on it; avoids mid-render session creation). */
    @ModelAttribute
    public void ensureSession(jakarta.servlet.http.HttpServletRequest request) {
        if (request.getSession(false) == null) {
            request.getSession(true);
        }
    }

    /** Base URL for pagination links: current URI + query string without the "page" parameter. */
    @ModelAttribute("pageBase")
    public String pageBase(jakarta.servlet.http.HttpServletRequest request) {
        String uri = request.getRequestURI();
        String qs = request.getQueryString();
        if (qs == null || qs.isBlank()) {
            return uri + "?";
        }
        StringBuilder kept = new StringBuilder();
        for (String pair : qs.split("&")) {
            if (!pair.isBlank() && !pair.startsWith("page=")) {
                kept.append(pair).append('&');
            }
        }
        return uri + "?" + kept;
    }
}

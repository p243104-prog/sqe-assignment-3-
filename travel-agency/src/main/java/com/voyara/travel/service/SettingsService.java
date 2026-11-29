package com.voyara.travel.service;

import com.voyara.travel.entity.WebsiteSetting;
import com.voyara.travel.repository.WebsiteSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Key/value site settings (site name, contact details, bank transfer details,
 * social links). Defaults are used until an admin overrides them.
 */
@Service
public class SettingsService {

    public static final String[] KEYS = {
            "siteName", "tagline",
            "contactEmail", "contactPhone", "contactAddress",
            "bankName", "bankAccountName", "bankAccountNumber", "bankSwift",
            "paymentInstructions",
            "instagramUrl", "facebookUrl", "xUrl",
            "footerNote"
    };

    private static final Map<String, String> DEFAULTS = Map.ofEntries(
            Map.entry("siteName", "Voyara"),
            Map.entry("tagline", "Journeys, curated slowly."),
            Map.entry("contactEmail", "hello@voyara.travel"),
            Map.entry("contactPhone", "+1 (555) 014-2288"),
            Map.entry("contactAddress", "14 Harbour Lane, Suite 300, New York, NY"),
            Map.entry("bankName", "Meridian Trust Bank"),
            Map.entry("bankAccountName", "Voyara Travel LLC"),
            Map.entry("bankAccountNumber", "8841 2209 7765"),
            Map.entry("bankSwift", "MTBKY33X"),
            Map.entry("paymentInstructions", "Transfer the exact total to the account above and include your booking reference as the transfer message. Payments are verified by our team within one business day."),
            Map.entry("instagramUrl", "https://instagram.com"),
            Map.entry("facebookUrl", "https://facebook.com"),
            Map.entry("xUrl", "https://x.com"),
            Map.entry("footerNote", "Licensed & bonded tour operator. Demo content - replace with your own business details.")
    );

    private final WebsiteSettingRepository repo;

    public SettingsService(WebsiteSettingRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Map<String, String> all() {
        Map<String, String> map = new LinkedHashMap<>();
        for (String key : KEYS) {
            String value = repo.findBySettingKey(key)
                    .map(WebsiteSetting::getSettingValue)
                    .filter(v -> v != null && !v.isBlank())
                    .orElseGet(() -> DEFAULTS.getOrDefault(key, ""));
            map.put(key, value);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public String get(String key) {
        return all().getOrDefault(key, "");
    }

    @Transactional
    public void save(Map<String, String> values) {
        for (String key : KEYS) {
            String value = values.get(key);
            if (value == null) {
                continue;
            }
            WebsiteSetting setting = repo.findBySettingKey(key).orElseGet(WebsiteSetting::new);
            setting.setSettingKey(key);
            setting.setSettingValue(value.trim());
            repo.save(setting);
        }
    }
}

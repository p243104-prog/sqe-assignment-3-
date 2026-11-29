package com.voyara.travel.web;

import com.voyara.travel.service.CatalogService;
import com.voyara.travel.service.ContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class HomeController {

    private final CatalogService catalog;
    private final ContentService content;

    public HomeController(CatalogService catalog, ContentService content) {
        this.catalog = catalog;
        this.content = content;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredDestinations", catalog.featuredDestinations());
        model.addAttribute("featuredPackages", catalog.featuredPackages());
        model.addAttribute("categories", catalog.activeCategories());
        model.addAttribute("testimonials", content.approved());
        model.addAttribute("recentPosts", content.recent(3));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("destinations", catalog.destinationCount());
        stats.put("packages", catalog.packageCount());
        stats.put("stories", content.recent(3).size() > 0 ? content.published(org.springframework.data.domain.PageRequest.of(0, 100)).getTotalElements() : 0);
        model.addAttribute("stats", stats);
        return "index";
    }
}

package com.voyara.travel.web;

import com.voyara.travel.service.ContentService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class BlogController {

    private final ContentService content;

    public BlogController(ContentService content) {
        this.content = content;
    }

    @GetMapping("/blog")
    public String blog(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("posts", content.published(PageRequest.of(Math.max(0, page), 6)));
        return "blog/list";
    }

    @GetMapping("/blog/{slug}")
    public String post(@PathVariable String slug, Model model) {
        com.voyara.travel.entity.BlogPost post;
        try {
            post = content.read(slug);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("post", post);
        model.addAttribute("related", content.related(post.getId()));
        return "blog/detail";
    }
}

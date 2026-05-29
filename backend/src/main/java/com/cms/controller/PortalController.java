package com.cms.controller;

import com.cms.dto.ArticleDtos.ArticleResponse;
import com.cms.service.ArticleService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/portal")
public class PortalController {
    private final ArticleService articleService;
    public PortalController(ArticleService articleService) { this.articleService = articleService; }

    @GetMapping("/articles")
    public List<ArticleResponse> list() { return articleService.portalList(); }

    @GetMapping("/articles/{slug}")
    public ArticleResponse detail(@PathVariable String slug) { return articleService.portalDetail(slug); }
}

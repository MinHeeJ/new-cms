package com.cms.controller;

import com.cms.dto.ArticleDtos.*;
import com.cms.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {
    private final ArticleService articleService;
    public AdminArticleController(ArticleService articleService) { this.articleService = articleService; }

    @GetMapping
    public List<ArticleResponse> list(@RequestParam(required = false) Long folderId) { return articleService.adminList(folderId); }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable Long id) { return articleService.get(id); }

    @PostMapping
    public ArticleResponse create(@Valid @RequestBody ArticleCreateRequest req) { return articleService.create(req); }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleUpdateRequest req) { return articleService.update(id, req); }

    @PatchMapping("/{id}/status")
    public ArticleResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest req) { return articleService.changeStatus(id, req); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { articleService.delete(id); }
}

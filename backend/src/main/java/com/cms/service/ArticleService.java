package com.cms.service;

import com.cms.dto.ArticleDtos.*;
import com.cms.entity.ArticleStatus;
import com.cms.entity.CmsArticle;
import com.cms.exception.ApiException;
import com.cms.repository.CmsArticleRepository;
import com.cms.repository.CmsFolderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class ArticleService {
    private final CmsArticleRepository articleRepository;
    private final CmsFolderRepository folderRepository;

    public ArticleService(CmsArticleRepository articleRepository, CmsFolderRepository folderRepository) {
        this.articleRepository = articleRepository;
        this.folderRepository = folderRepository;
    }

    public List<ArticleResponse> adminList(Long folderId) {
        var list = (folderId == null) ? articleRepository.findAll() : articleRepository.findByFolderIdOrderByUpdatedAtDesc(folderId);
        return list.stream().map(this::toResponse).toList();
    }

    public ArticleResponse get(Long id) {
        return toResponse(articleRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다.")));
    }

    public ArticleResponse create(ArticleCreateRequest req) {
        validateFolder(req.folderId());
        if (articleRepository.existsBySlug(req.slug())) throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 slug입니다.");
        CmsArticle a = new CmsArticle();
        fill(a, req.folderId(), req.title(), req.slug(), req.markdownContent(), req.status());
        return toResponse(articleRepository.save(a));
    }

    public ArticleResponse update(Long id, ArticleUpdateRequest req) {
        var a = articleRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        validateFolder(req.folderId());
        if (!a.getSlug().equals(req.slug()) && articleRepository.existsBySlug(req.slug())) throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 slug입니다.");
        fill(a, req.folderId(), req.title(), req.slug(), req.markdownContent(), req.status());
        return toResponse(articleRepository.save(a));
    }

    public ArticleResponse changeStatus(Long id, StatusChangeRequest req) {
        var a = articleRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        a.setStatus(req.status());
        if (req.status() == ArticleStatus.PUBLISHED && a.getPublishedAt() == null) a.setPublishedAt(OffsetDateTime.now(ZoneOffset.UTC));
        return toResponse(articleRepository.save(a));
    }

    public void delete(Long id) { articleRepository.deleteById(id); }

    public List<ArticleResponse> portalList() {
        return articleRepository.findByStatusOrderByPublishedAtDesc(ArticleStatus.PUBLISHED).stream().map(this::toResponse).toList();
    }

    public ArticleResponse portalDetail(String slug) {
        return toResponse(articleRepository.findBySlugAndStatus(slug, ArticleStatus.PUBLISHED).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다.")));
    }

    private void fill(CmsArticle a, Long folderId, String title, String slug, String markdown, ArticleStatus status) {
        a.setFolderId(folderId); a.setTitle(title); a.setSlug(slug); a.setMarkdownContent(markdown); a.setStatus(status);
        if (status == ArticleStatus.PUBLISHED && a.getPublishedAt() == null) a.setPublishedAt(OffsetDateTime.now(ZoneOffset.UTC));
        if (status != ArticleStatus.PUBLISHED) a.setPublishedAt(null);
    }

    private void validateFolder(Long folderId) { if (!folderRepository.existsById(folderId)) throw new ApiException(HttpStatus.BAD_REQUEST, "folderId가 유효하지 않습니다."); }

    private ArticleResponse toResponse(CmsArticle a) {
        return new ArticleResponse(a.getId(), a.getFolderId(), a.getTitle(), a.getSlug(), a.getMarkdownContent(), a.getStatus(), a.getPublishedAt(), a.getUpdatedAt());
    }
}

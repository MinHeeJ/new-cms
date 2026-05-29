package com.cms.dto;

import com.cms.entity.ArticleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public class ArticleDtos {
    public record ArticleResponse(Long id, Long folderId, String title, String slug, String markdownContent, ArticleStatus status, OffsetDateTime publishedAt, OffsetDateTime updatedAt) {}
    public record ArticleCreateRequest(@NotNull Long folderId, @NotBlank String title, @NotBlank String slug, @NotBlank String markdownContent, @NotNull ArticleStatus status) {}
    public record ArticleUpdateRequest(@NotNull Long folderId, @NotBlank String title, @NotBlank String slug, @NotBlank String markdownContent, @NotNull ArticleStatus status) {}
    public record StatusChangeRequest(@NotNull ArticleStatus status) {}
}

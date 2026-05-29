package com.cms.repository;

import com.cms.entity.ArticleStatus;
import com.cms.entity.CmsArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CmsArticleRepository extends JpaRepository<CmsArticle, Long> {
    List<CmsArticle> findByStatusOrderByPublishedAtDesc(ArticleStatus status);
    List<CmsArticle> findByFolderIdOrderByUpdatedAtDesc(Long folderId);
    Optional<CmsArticle> findBySlugAndStatus(String slug, ArticleStatus status);
    boolean existsBySlug(String slug);
    long countByFolderId(Long folderId);
}

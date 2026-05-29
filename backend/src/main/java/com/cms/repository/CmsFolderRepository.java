package com.cms.repository;

import com.cms.entity.CmsFolder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CmsFolderRepository extends JpaRepository<CmsFolder, Long> {
    Optional<CmsFolder> findBySlug(String slug);
    boolean existsBySlug(String slug);
    long countByParentId(Long parentId);
}

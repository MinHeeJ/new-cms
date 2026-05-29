package com.cms.service;

import com.cms.dto.FolderDtos.*;
import com.cms.entity.CmsFolder;
import com.cms.exception.ApiException;
import com.cms.repository.CmsArticleRepository;
import com.cms.repository.CmsFolderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FolderService {
    private final CmsFolderRepository folderRepository;
    private final CmsArticleRepository articleRepository;

    public FolderService(CmsFolderRepository folderRepository, CmsArticleRepository articleRepository) {
        this.folderRepository = folderRepository;
        this.articleRepository = articleRepository;
    }

    public List<FolderTreeNode> tree() {
        var all = folderRepository.findAll();
        Map<Long, List<CmsFolder>> byParent = new HashMap<>();
        for (var f : all) byParent.computeIfAbsent(f.getParentId(), k -> new ArrayList<>()).add(f);
        return build(null, byParent, 0);
    }

    private List<FolderTreeNode> build(Long parentId, Map<Long, List<CmsFolder>> byParent, int depth) {
        if (depth > 7) return List.of();
        return byParent.getOrDefault(parentId, List.of()).stream()
                .sorted(Comparator.comparing(CmsFolder::getSortOrder))
                .map(f -> new FolderTreeNode(f.getId(), f.getParentId(), f.getName(), f.getSlug(), f.getSortOrder(), build(f.getId(), byParent, depth + 1)))
                .toList();
    }

    public FolderResponse create(FolderCreateRequest req) {
        validateParent(req.parentId());
        if (folderRepository.existsBySlug(req.slug())) throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 slug입니다.");
        CmsFolder f = new CmsFolder();
        f.setParentId(req.parentId()); f.setName(req.name()); f.setSlug(req.slug()); f.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
        return toResponse(folderRepository.save(f));
    }

    public FolderResponse update(Long id, FolderUpdateRequest req) {
        var f = folderRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "폴더를 찾을 수 없습니다."));
        validateParent(req.parentId());
        if (!f.getSlug().equals(req.slug()) && folderRepository.existsBySlug(req.slug())) throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 slug입니다.");
        if (isCycle(id, req.parentId())) throw new ApiException(HttpStatus.BAD_REQUEST, "순환 참조는 허용되지 않습니다.");
        f.setParentId(req.parentId()); f.setName(req.name()); f.setSlug(req.slug()); f.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
        return toResponse(folderRepository.save(f));
    }

    public void delete(Long id) {
        var f = folderRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "폴더를 찾을 수 없습니다."));
        if (articleRepository.countByFolderId(id) > 0 || folderRepository.countByParentId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "하위 폴더 또는 게시글이 있어 삭제할 수 없습니다.");
        }
        folderRepository.delete(f);
    }

    private void validateParent(Long parentId) {
        if (parentId != null && !folderRepository.existsById(parentId)) throw new ApiException(HttpStatus.BAD_REQUEST, "parentId가 유효하지 않습니다.");
    }

    private boolean isCycle(Long id, Long parentId) {
        Long cur = parentId;
        while (cur != null) {
            if (cur.equals(id)) return true;
            cur = folderRepository.findById(cur).map(CmsFolder::getParentId).orElse(null);
        }
        return false;
    }

    private FolderResponse toResponse(CmsFolder f) {
        return new FolderResponse(f.getId(), f.getParentId(), f.getName(), f.getSlug(), f.getSortOrder());
    }
}

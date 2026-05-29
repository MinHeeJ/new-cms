package com.cms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public class FolderDtos {
    public record FolderResponse(Long id, Long parentId, String name, String slug, Integer sortOrder) {}
    public record FolderTreeNode(Long id, Long parentId, String name, String slug, Integer sortOrder, List<FolderTreeNode> children) {}
    public record FolderCreateRequest(Long parentId, @NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 120) String slug, Integer sortOrder) {}
    public record FolderUpdateRequest(Long parentId, @NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 120) String slug, Integer sortOrder) {}
}

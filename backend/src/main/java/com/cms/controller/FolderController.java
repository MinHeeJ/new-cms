package com.cms.controller;

import com.cms.dto.FolderDtos.*;
import com.cms.service.FolderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/folders")
public class FolderController {
    private final FolderService folderService;
    public FolderController(FolderService folderService) { this.folderService = folderService; }

    @GetMapping("/tree")
    public List<FolderTreeNode> tree() { return folderService.tree(); }

    @PostMapping
    public FolderResponse create(@Valid @RequestBody FolderCreateRequest req) { return folderService.create(req); }

    @PutMapping("/{id}")
    public FolderResponse update(@PathVariable Long id, @Valid @RequestBody FolderUpdateRequest req) { return folderService.update(id, req); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { folderService.delete(id); }
}

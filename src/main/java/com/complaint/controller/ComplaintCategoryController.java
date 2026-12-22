package com.complaint.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.complaint.entity.ComplaintCategory;
import com.complaint.service.ComplaintService;
import com.complaint.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class ComplaintCategoryController {

    private final ComplaintService categoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintCategory>> create(@Valid @RequestBody ComplaintCategory category) {
        ComplaintCategory saved = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created", saved));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComplaintCategory>>> getAllActive() {
        return ResponseEntity.ok(ApiResponse.ok("Active categories", categoryService.getAllActive()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintCategory>> getById(@PathVariable Long id) {
        ComplaintCategory category = categoryService.getById(id);
        return ResponseEntity.ok(ApiResponse.ok("Category fetched", category));
    }

}
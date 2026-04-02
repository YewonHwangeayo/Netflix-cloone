package com.netflix.clone.demo.controller;

import com.netflix.clone.demo.entity.Category;
import com.netflix.clone.demo.repository.CategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "카테고리 목록")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @Operation(summary = "카테고리 이름 목록")
    @GetMapping
    public ResponseEntity<List<String>> list() {
        List<String> names = categoryRepository.findAll().stream()
                .map(Category::getName)
                .toList();
        return ResponseEntity.ok(names);
    }
}


package com.smm.panel.controller;

import com.smm.panel.entity.Category;
import com.smm.panel.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<Category>> getCategories(
            @RequestParam(required = false) String network,
            org.springframework.data.domain.Pageable pageable) {
        if (network != null && !network.isEmpty()) {
            return ResponseEntity.ok(categoryRepository.findByNetworkName(network, pageable));
        }
        return ResponseEntity.ok(categoryRepository.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        Category cat = categoryRepository.findById(id).orElse(null);
        if (cat == null) return ResponseEntity.notFound().build();

        if (req.containsKey("sortOrder")) {
            cat.setSortOrder(Integer.parseInt(req.get("sortOrder").toString()));
        }
        if (req.containsKey("active")) {
            cat.setActive(Boolean.parseBoolean(req.get("active").toString()));
        }

        return ResponseEntity.ok(categoryRepository.save(cat));
    }
}

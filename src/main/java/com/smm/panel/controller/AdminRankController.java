package com.smm.panel.controller;

import com.smm.panel.entity.UserRank;
import com.smm.panel.repository.UserRankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/ranks")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRankController {

    private final UserRankRepository userRankRepository;

    @GetMapping
    public ResponseEntity<Page<UserRank>> getRanks(Pageable pageable) {
        org.springframework.data.domain.Pageable sortedPageable = org.springframework.data.domain.PageRequest.of(
            pageable.getPageNumber(), 
            pageable.getPageSize(), 
            org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "minDeposit")
        );
        return ResponseEntity.ok(userRankRepository.findAll(sortedPageable));
    }

    @PostMapping
    public ResponseEntity<UserRank> createRank(@RequestBody UserRank rank) {
        return ResponseEntity.ok(userRankRepository.save(rank));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRank(@PathVariable Long id, @RequestBody UserRank req) {
        UserRank rank = userRankRepository.findById(id).orElse(null);
        if (rank == null) return ResponseEntity.notFound().build();
        
        rank.setName(req.getName());
        rank.setMinDeposit(req.getMinDeposit());
        rank.setDiscountPercent(req.getDiscountPercent());
        
        return ResponseEntity.ok(userRankRepository.save(rank));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRank(@PathVariable Long id) {
        if (!userRankRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRankRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}

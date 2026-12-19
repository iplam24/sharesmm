package com.smm.panel.controller;

import com.smm.panel.entity.Network;
import com.smm.panel.repository.NetworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/networks")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminNetworkController {

    private final NetworkRepository networkRepository;

    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<Network>> getNetworks(org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(networkRepository.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNetwork(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        Network nw = networkRepository.findById(id).orElse(null);
        if (nw == null) return ResponseEntity.notFound().build();

        if (req.containsKey("sortOrder")) {
            nw.setSortOrder(Integer.parseInt(req.get("sortOrder").toString()));
        }
        if (req.containsKey("imageUrl")) {
            nw.setImageUrl(req.get("imageUrl") != null ? req.get("imageUrl").toString() : null);
        }

        return ResponseEntity.ok(networkRepository.save(nw));
    }
}

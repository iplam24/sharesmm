package com.smm.panel.repository;

import com.smm.panel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
    org.springframework.data.domain.Page<Category> findByNetworkName(String networkName, org.springframework.data.domain.Pageable pageable);
}
